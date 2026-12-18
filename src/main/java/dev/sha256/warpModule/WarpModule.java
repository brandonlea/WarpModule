package dev.sha256.warpModule;

import dev.sha256.shaCore.module.Module;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.scheduler.BukkitTask;

public final class WarpModule extends Module {

    public static final String USE = "warps.use";

    private WarpService service;

    @Override
    protected void onStart() {
        WarpSettings settings = registerConfig(new WarpSettings(this));
        WarpStorage storage = registerConfig(new WarpStorage(this));
        service = new WarpService(this, storage, settings);

        if (Bukkit.getPluginManager().getPermission(USE) == null) {
            Bukkit.getPluginManager().addPermission(
                    new Permission(USE, "Use warps and the warp menu", PermissionDefault.TRUE));
        }

        registerListener(new WarpListener(service));
        WarpCommands.all(this, service).forEach(this::registerCommand);
        registerPlaceholder("warp_count", player -> String.valueOf(service.visibleTo(player).size()));

        getLogger().info("Loaded " + storage.getAll().size() + " warps");
    }

    @Override
    protected void onStop() {
        Bukkit.getPluginManager().removePermission(USE);
        if (service != null) {
            service.cancelAll();
        }
    }

    public void openMenu(Player player) {
        if (service.visibleTo(player).isEmpty()) {
            service.getSettings().send(player, "no-warps");
            return;
        }
        new WarpMenu(this, service, player).open();
    }

    public BukkitTask later(Runnable task, long delayTicks) {
        return runLater(task, delayTicks);
    }
}
