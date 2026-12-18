package dev.sha256.warpModule;

import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.command.argument.Args;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class WarpCommands {

    private WarpCommands() {
    }

    public static List<BaseCommand> all(WarpModule module, WarpService service) {
        return List.of(new WarpCommand(module, service), new WarpsCommand(module, service), new SetWarpCommand(service),
                new DelWarpCommand(service), new SetWarpIconCommand(service));
    }

    private static final class WarpCommand extends BaseCommand {

        private final WarpModule module;
        private final WarpService service;

        WarpCommand(WarpModule module, WarpService service) {
            super("warp");
            this.module = module;
            this.service = service;
            permission(WarpModule.USE);
            description("Teleport to a warp, or open the warp menu");
            playerOnly();
            optionalArg("name", new WarpArgument(service, true));
        }

        @Override
        protected void execute(CommandContext context) {
            Warp warp = context.getOrDefault("name", null);
            if (warp == null) {
                module.openMenu(context.player());
                return;
            }
            service.teleport(context.player(), warp);
        }
    }

    private static final class WarpsCommand extends BaseCommand {

        private final WarpModule module;

        WarpsCommand(WarpModule module, WarpService service) {
            super("warps");
            this.module = module;
            permission(WarpModule.USE);
            description("Open the warp menu");
            playerOnly();
        }

        @Override
        protected void execute(CommandContext context) {
            module.openMenu(context.player());
        }
    }

    private static final class SetWarpCommand extends BaseCommand {

        private final WarpService service;

        SetWarpCommand(WarpService service) {
            super("setwarp");
            this.service = service;
            permission("warps.admin");
            description("Create a warp, or move one to where you stand");
            playerOnly();
            arg("name", Args.word());
        }

        @Override
        protected void execute(CommandContext context) {
            String name = context.get("name");
            Player player = context.player();
            WarpSettings settings = service.getSettings();
            if (!WarpService.isValidName(name)) {
                settings.send(player, "invalid-name");
                return;
            }
            Warp existing = service.getStorage().get(name);
            if (existing != null) {
                service.getStorage().put(existing.movedTo(player.getLocation()));
                settings.send(player, "warp-moved", "warp", existing.name());
                return;
            }
            service.getStorage().put(Warp.at(name, player.getLocation(), null));
            settings.send(player, "warp-set", "warp", name);
        }
    }

    private static final class DelWarpCommand extends BaseCommand {

        private final WarpService service;

        DelWarpCommand(WarpService service) {
            super("delwarp");
            this.service = service;
            permission("warps.admin");
            description("Delete a warp");
            arg("name", new WarpArgument(service, false));
        }

        @Override
        protected void execute(CommandContext context) {
            Warp warp = context.get("name");
            service.getStorage().remove(warp.name());
            service.getSettings().send(context.sender(), "warp-deleted", "warp", warp.name());
        }
    }

    private static final class SetWarpIconCommand extends BaseCommand {

        private final WarpService service;

        SetWarpIconCommand(WarpService service) {
            super("setwarpicon");
            this.service = service;
            permission("warps.admin");
            description("Use the item in your hand as a warp's menu icon");
            playerOnly();
            arg("name", new WarpArgument(service, false));
        }

        @Override
        protected void execute(CommandContext context) {
            Warp warp = context.get("name");
            ItemStack hand = context.player().getInventory().getItemInMainHand();
            if (hand.getType().isAir()) {
                service.getSettings().send(context.player(), "icon-no-item");
                return;
            }
            ItemStack icon = hand.clone();
            icon.setAmount(1);
            service.getStorage().put(warp.withIcon(icon));
            service.getSettings().send(context.player(), "icon-set", "warp", warp.name());
        }
    }
}
