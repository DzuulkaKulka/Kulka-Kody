package xyz.kulka.code;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import xyz.kulka.config.ConfigManager;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class CodeManager {

    private final File file;
    private final ConfigManager config;
    private final Map<String, Code> codes = new LinkedHashMap<>();

    public CodeManager(Plugin plugin, ConfigManager config) {
        this.file = new File(plugin.getDataFolder(), "codes.yml");
        this.config = config;
    }

    public void load() {
        codes.clear();
        if (!file.exists()) {
            save();
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = yaml.getConfigurationSection("codes");
        if (section == null) return;

        for (String key : section.getKeys(false)) {
            ConfigurationSection cs = section.getConfigurationSection(key);
            if (cs == null) continue;

            Code code = new Code(key,
                    cs.getInt("max-uses", config.getDefaultMaxUses()),
                    cs.getInt("max-player-uses", config.getDefaultMaxPlayerUses()),
                    cs.getInt("max-ip-uses", config.getDefaultMaxIpUses()),
                    cs.getBoolean("enabled", config.getDefaultEnabled()),
                    cs.getString("message", config.getDefaultMessage()));
            code.setMinPlaytimeSeconds(cs.getLong("min-playtime-seconds", 0));
            code.setCooldownSeconds(cs.getLong("cooldown-seconds", 0));
            code.setCommands(new ArrayList<>(cs.getStringList("commands")));
            codes.put(key.toLowerCase(), code);
        }
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Code code : codes.values()) {
            String path = "codes." + code.getName();
            yaml.set(path + ".commands", code.getCommands());
            yaml.set(path + ".max-uses", code.getMaxUses());
            yaml.set(path + ".max-player-uses", code.getMaxPlayerUses());
            yaml.set(path + ".max-ip-uses", code.getMaxIpUses());
            yaml.set(path + ".min-playtime-seconds", code.getMinPlaytimeSeconds());
            yaml.set(path + ".cooldown-seconds", code.getCooldownSeconds());
            yaml.set(path + ".enabled", code.isEnabled());
            yaml.set(path + ".message", code.getMessage());
        }
        try {
            file.getParentFile().mkdirs();
            yaml.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Code createCode(String name) {
        Code code = new Code(name,
                config.getDefaultMaxUses(),
                config.getDefaultMaxPlayerUses(),
                config.getDefaultMaxIpUses(),
                config.getDefaultEnabled(),
                config.getDefaultMessage());
        code.setCooldownSeconds(config.getDefaultCooldownSeconds());
        return code;
    }

    public Code getCode(String name) {
        return codes.get(name.toLowerCase());
    }

    public void addCode(Code code) {
        codes.put(code.getName().toLowerCase(), code);
        save();
    }

    public void removeCode(String name) {
        codes.remove(name.toLowerCase());
        save();
    }

    public Collection<Code> getCodes() {
        return codes.values();
    }

    public boolean exists(String name) {
        return codes.containsKey(name.toLowerCase());
    }
}
