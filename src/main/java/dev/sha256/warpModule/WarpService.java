package dev.sha256.warpModule;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

public class WarpService {

    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_-]{1,32}");

    private final WarpModule module;
    private final WarpStorage storage;
    private final WarpSettings settings;
    private final Map<UUID, Pending> pending = new ConcurrentHashMap<>();

    public WarpService(WarpModule module, WarpStorage storage, WarpSettings settings) {
        this.module = module;
        this.storage = storage;
        this.settings = settings;
    }

    public static boolean isValidName(String name) {
        return VALID_NAME.matcher(name).matches();
    }

    public boolean canAccess(CommandSender sender, Warp warp) {
        return !settings.isPerWarpPermissions()
                || sender.hasPermission(warp.permission())
                || sender.hasPermission("warps.warp.*")
                || sender.hasPermission("warps.admin");
    }

    public List<Warp> visibleTo(CommandSender sender) {
        if (!settings.isHideLocked()) {
            return storage.getAll();
        }
        return storage.getAll().stream().filter(warp -> canAccess(sender, warp)).toList();
    }

    public void teleport(Player player, Warp warp) {
        if (!canAccess(player, warp)) {
            settings.send(player, "no-access", "warp", warp.name());
            return;
        }
        if (warp.location() == null) {
            settings.send(player, "world-missing", "warp", warp.name());
            return;
        }

        cancel(player);
        int delay = settings.getDelay();
        if (delay <= 0 || player.hasPermission("warps.delay.bypass")) {
            arrive(player, warp);
            return;
        }

        settings.send(player, "teleporting", "warp", warp.name(), "seconds", delay);
        BukkitTask task = module.later(() -> {
            pending.remove(player.getUniqueId());
            arrive(player, warp);
        }, delay * 20L);
        pending.put(player.getUniqueId(), new Pending(player.getLocation().getBlock(), task));
    }

    public void moved(Player player, Location to) {
        Pending wait = pending.get(player.getUniqueId());
        if (wait == null || !settings.isCancelOnMove() || to == null) {
            return;
        }
        Block block = to.getBlock();
        if (!block.equals(wait.start())) {
            cancel(player);
            settings.send(player, "cancelled-move");
        }
    }

    public void damaged(Player player) {
        if (settings.isCancelOnDamage() && pending.containsKey(player.getUniqueId())) {
            cancel(player);
            settings.send(player, "cancelled-damage");
        }
    }

    public void cancel(Player player) {
        Pending wait = pending.remove(player.getUniqueId());
        if (wait != null) {
            wait.task().cancel();
        }
    }

    public void cancelAll() {
        pending.values().forEach(wait -> wait.task().cancel());
        pending.clear();
    }

    private void arrive(Player player, Warp warp) {
        Location location = warp.location();
        if (!player.isOnline()) {
            return;
        }
        if (location == null) {
            settings.send(player, "world-missing", "warp", warp.name());
            return;
        }
        player.teleport(location);
        if (!settings.getSound().isEmpty()) {
            player.playSound(location, settings.getSound(), 1f, 1f);
        }
        settings.send(player, "teleported", "warp", warp.name());
    }

    public WarpStorage getStorage() {
        return storage;
    }

    public WarpSettings getSettings() {
        return settings;
    }

    private record Pending(Block start, BukkitTask task) {
    }
}
