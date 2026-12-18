package dev.sha256.warpModule;

import dev.sha256.shaCore.module.Module;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

public final class WarpModule extends Module {

    private WarpService service;

    @Override
    protected void onStart() {
        WarpSettings settings = registerConfig(new WarpSettings(this));
        WarpStorage storage = registerConfig(new WarpStorage(this));
        service = new WarpService(this, storage, settings);

        registerListener(new WarpListener(service));
        WarpCommands.all(this, service).forEach(this::registerCommand);
        registerPlaceholder("warp_count", player -> String.valueOf(service.visibleTo(player).size()));

        getLogger().info("Loaded " + storage.getAll().size() + " warps");
    }

    @Override
    protected void onStop() {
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
