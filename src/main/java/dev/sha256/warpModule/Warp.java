package dev.sha256.warpModule;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;

public record Warp(String name, String world, double x, double y, double z, float yaw, float pitch, ItemStack icon) {

    public static Warp at(String name, Location location, ItemStack icon) {
        return new Warp(name, location.getWorld().getName(), location.getX(), location.getY(), location.getZ(),
                location.getYaw(), location.getPitch(), icon);
    }

    public Location location() {
        World loaded = Bukkit.getWorld(world);
        return loaded == null ? null : new Location(loaded, x, y, z, yaw, pitch);
    }

    public Warp withIcon(ItemStack icon) {
        return new Warp(name, world, x, y, z, yaw, pitch, icon);
    }

    public Warp movedTo(Location location) {
        return at(name, location, icon);
    }

    public String permission() {
        return "warps.warp." + name.toLowerCase();
    }
}
