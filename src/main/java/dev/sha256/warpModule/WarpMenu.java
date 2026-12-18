package dev.sha256.warpModule;

import dev.sha256.shaCore.menu.PaginatedMenu;
import dev.sha256.shaCore.util.ColorUtil;
import dev.sha256.shaCore.util.ItemBuilder;
import dev.sha256.shaCore.util.Placeholders;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class WarpMenu extends PaginatedMenu<Warp> {

    private final WarpModule module;
    private final WarpService service;

    public WarpMenu(WarpModule module, WarpService service, Player player) {
        super(ColorUtil.color(Placeholders.apply(player, service.getSettings().getMenuTitle())),
                service.getSettings().getMenuRows(), player);
        this.module = module;
        this.service = service;
    }

    @Override
    protected List<Warp> getEntries() {
        return service.visibleTo(getPlayer());
    }

    @Override
    protected ItemStack createItem(Warp warp) {
        WarpSettings settings = service.getSettings();
        boolean open = service.canAccess(getPlayer(), warp);
        Object[] values = {
                "warp", warp.name(),
                "world", warp.world(),
                "x", (int) Math.floor(warp.x()),
                "y", (int) Math.floor(warp.y()),
                "z", (int) Math.floor(warp.z())
        };

        if (!open) {
            return new ItemBuilder(Material.GRAY_DYE)
                    .name(settings.text("menu.locked-name", values))
                    .lore(settings.lines("menu.locked-lore", values))
                    .build();
        }

        ItemStack icon = warp.icon() != null ? warp.icon().clone() : new ItemStack(settings.getDefaultIcon());
        icon.setAmount(1);
        ItemMeta meta = icon.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(settings.text("menu.name", values));
            meta.setLore(settings.lines("menu.lore", values));
            meta.addItemFlags(ItemFlag.values());
            icon.setItemMeta(meta);
        }
        return icon;
    }

    @Override
    protected void onEntryClick(Warp warp, InventoryClickEvent event) {
        Player player = getPlayer();
        module.later(() -> {
            player.closeInventory();
            service.teleport(player, warp);
        }, 1L);
    }
}
