package xyz.kulka.config;

import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ConfigManager {

    private final Plugin plugin;
    private YamlConfiguration messages;
    private YamlConfiguration gui;

    public ConfigManager(Plugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        messages = loadYaml("messages.yml");
        gui = loadYaml("gui.yml");
    }

    private YamlConfiguration loadYaml(String name) {
        File file = new File(plugin.getDataFolder(), name);
        if (!file.exists()) {
            plugin.saveResource(name, false);
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        InputStream defaults = plugin.getResource(name);
        if (defaults != null) {
            config.setDefaults(YamlConfiguration.loadConfiguration(
                    new InputStreamReader(defaults, StandardCharsets.UTF_8)));
        }
        return config;
    }

    // ===== Messages =====

    public String getPrefix() {
        return messages.getString("prefix", "");
    }

    public String getMessage(String key) {
        return Objects.requireNonNullElse(messages.getString(key), "<red>Missing: " + key);
    }

    public String getInputPrompt(String type) {
        return Objects.requireNonNullElse(messages.getString("input." + type), "Wpisz wartość:");
    }

    public String getCancelHint() {
        return messages.getString("input.cancel-hint", "<dark_gray>Wpisz <white>anuluj<dark_gray>, aby anulować");
    }

    public String getCancelWord() {
        return messages.getString("input.cancel-word", "anuluj");
    }

    // ===== GUI =====

    public String guiString(String path) {
        return guiString(path, "");
    }

    public String guiString(String path, String def) {
        return Objects.requireNonNullElse(gui.getString(path), def);
    }

    public int guiInt(String path, int def) {
        return gui.isInt(path) ? gui.getInt(path) : def;
    }

    public Material guiMaterial(String path) {
        String name = guiString(path, "STONE");
        try {
            return Material.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Material.STONE;
        }
    }

    public List<String> guiLore(String path) {
        return gui.getStringList(path);
    }

    public List<String> guiLore(String path, String... replacements) {
        List<String> raw = gui.getStringList(path);
        List<String> result = new ArrayList<>(raw.size());
        for (String line : raw) {
            String replaced = line;
            for (int i = 0; i < replacements.length - 1; i += 2) {
                replaced = replaced.replace(replacements[i], replacements[i + 1]);
            }
            result.add(replaced);
        }
        return result;
    }

    public String guiReplace(String path, String... replacements) {
        String text = gui.getString(path, "");
        for (int i = 0; i < replacements.length - 1; i += 2) {
            text = text.replace(replacements[i], replacements[i + 1]);
        }
        return text;
    }

    public String statusText(boolean enabled) {
        return enabled
                ? gui.getString("status.enabled", "<green>Włączony")
                : gui.getString("status.disabled", "<red>Wyłączony");
    }

    public String infinity() {
        return gui.getString("infinity", "∞");
    }

    public int maxLoreLength() {
        return gui.getInt("max-lore-length", 35);
    }

    public String glassMaterial() {
        return gui.getString("glass.material", "PURPLE_STAINED_GLASS_PANE");
    }

    public String glassName() {
        return gui.getString("glass.name", " ");
    }

    // ===== Config =====

    public String getDateFormat() {
        return plugin.getConfig().getString("date-format", "dd.MM.yyyy HH:mm");
    }

    public int getDefaultMaxUses() {
        return plugin.getConfig().getInt("defaults.max-uses", -1);
    }

    public int getDefaultMaxPlayerUses() {
        return plugin.getConfig().getInt("defaults.max-player-uses", 1);
    }

    public int getDefaultMaxIpUses() {
        return plugin.getConfig().getInt("defaults.max-ip-uses", 1);
    }

    public long getDefaultCooldownSeconds() {
        return plugin.getConfig().getLong("defaults.cooldown-seconds", 0);
    }

    public boolean getDefaultEnabled() {
        return plugin.getConfig().getBoolean("defaults.enabled", true);
    }

    public String getDefaultMessage() {
        return plugin.getConfig().getString("defaults.message",
                "<green>Pomyślnie użyto kodu <bold>%code%</bold><green>!");
    }

    public String formatLimit(int value) {
        return value == -1 ? infinity() : String.valueOf(value);
    }
}
