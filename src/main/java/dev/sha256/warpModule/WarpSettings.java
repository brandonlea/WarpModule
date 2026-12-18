package dev.sha256.warpModule;

import dev.sha256.shaCore.config.Config;
import dev.sha256.shaCore.module.Module;
import dev.sha256.shaCore.util.ColorUtil;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class WarpSettings extends Config {

    private final Module module;
    private int delay;
    private boolean cancelOnMove;
    private boolean cancelOnDamage;
    private String sound;
    private boolean perWarpPermissions;
    private boolean hideLocked;
    private String menuTitle;
    private int menuRows;
    private Material defaultIcon;

    public WarpSettings(Module module) {
        super(module, "config.yml");
        this.module = module;
    }

    @Override
    protected void setDefaults() {
        try (InputStream in = module.getResource("config.yml")) {
            if (in != null) {
                getConfig().setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8)));
            }
        } catch (IOException e) {
            getLogger().warning("Could not read the default config.yml");
        }
    }

    @Override
    protected void loadValues() {
        delay = Math.max(0, getConfig().getInt("teleport.delay"));
        cancelOnMove = getConfig().getBoolean("teleport.cancel-on-move");
        cancelOnDamage = getConfig().getBoolean("teleport.cancel-on-damage");
        sound = getConfig().getString("teleport.sound", "").trim();
        perWarpPermissions = getConfig().getBoolean("permissions.per-warp");
        hideLocked = getConfig().getBoolean("permissions.hide-locked");
        menuTitle = getConfig().getString("menu.title", "&8Warps");
        menuRows = Math.max(2, Math.min(6, getConfig().getInt("menu.rows", 6)));
        Material icon = Material.matchMaterial(getConfig().getString("menu.default-icon", "ENDER_PEARL"));
        defaultIcon = icon == null || !icon.isItem() || icon.isAir() ? Material.ENDER_PEARL : icon;
    }

    public String text(String key, Object... replacements) {
        String text = getConfig().getString(key, key);
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace("{" + replacements[i] + "}", String.valueOf(replacements[i + 1]));
        }
        return ColorUtil.color(text);
    }

    public List<String> lines(String key, Object... replacements) {
        return getConfig().getStringList(key).stream().map(line -> {
            String text = line;
            for (int i = 0; i + 1 < replacements.length; i += 2) {
                text = text.replace("{" + replacements[i] + "}", String.valueOf(replacements[i + 1]));
            }
            return ColorUtil.color(text);
        }).toList();
    }

    public void send(CommandSender sender, String key, Object... replacements) {
        sender.sendMessage(text("messages.prefix") + text("messages." + key, replacements));
    }

    public int getDelay() {
        return delay;
    }

    public boolean isCancelOnMove() {
        return cancelOnMove;
    }

    public boolean isCancelOnDamage() {
        return cancelOnDamage;
    }

    public String getSound() {
        return sound;
    }

    public boolean isPerWarpPermissions() {
        return perWarpPermissions;
    }

    public boolean isHideLocked() {
        return hideLocked;
    }

    public String getMenuTitle() {
        return menuTitle;
    }

    public int getMenuRows() {
        return menuRows;
    }

    public Material getDefaultIcon() {
        return defaultIcon;
    }
}
