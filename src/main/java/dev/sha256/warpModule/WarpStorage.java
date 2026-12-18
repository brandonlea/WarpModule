package dev.sha256.warpModule;

import dev.sha256.shaCore.config.Config;
import dev.sha256.shaCore.module.Module;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class WarpStorage extends Config {

    private final Map<String, Warp> warps = new TreeMap<>();

    public WarpStorage(Module module) {
        super(module, "warps.yml");
    }

    @Override
    protected void loadValues() {
        warps.clear();
        ConfigurationSection section = getConfig().getConfigurationSection("warps");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            ConfigurationSection s = section.getConfigurationSection(key);
            if (s == null || !s.isString("world")) {
                getLogger().warning("Skipping broken warp '" + key + "' in warps.yml");
                continue;
            }
            Warp warp = new Warp(s.getString("name", key), s.getString("world"),
                    s.getDouble("x"), s.getDouble("y"), s.getDouble("z"),
                    (float) s.getDouble("yaw"), (float) s.getDouble("pitch"), s.getItemStack("icon"));
            warps.put(key(warp.name()), warp);
        }
    }

    public void put(Warp warp) {
        warps.put(key(warp.name()), warp);
        ConfigurationSection s = getConfig().createSection("warps." + key(warp.name()));
        s.set("name", warp.name());
        s.set("world", warp.world());
        s.set("x", warp.x());
        s.set("y", warp.y());
        s.set("z", warp.z());
        s.set("yaw", warp.yaw());
        s.set("pitch", warp.pitch());
        s.set("icon", warp.icon());
        save();
    }

    public boolean remove(String name) {
        if (warps.remove(key(name)) == null) {
            return false;
        }
        getConfig().set("warps." + key(name), null);
        save();
        return true;
    }

    public Warp get(String name) {
        return warps.get(key(name));
    }

    public List<Warp> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(warps.values()));
    }

    public List<String> getNames() {
        return warps.values().stream().map(Warp::name).toList();
    }

    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
