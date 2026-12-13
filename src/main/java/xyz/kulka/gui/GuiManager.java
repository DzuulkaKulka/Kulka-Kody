package xyz.kulka.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.kulka.code.Code;
import xyz.kulka.code.CodeManager;
import xyz.kulka.config.ConfigManager;
import xyz.kulka.database.DatabaseManager;
import xyz.kulka.database.UsageEntry;
import xyz.kulka.util.Msg;
import xyz.kulka.util.Playtime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GuiManager {

    private final CodeManager codeManager;
    private final DatabaseManager database;
    private final ConfigManager config;
    private DateTimeFormatter dateFmt;

    public GuiManager(CodeManager codeManager, DatabaseManager database, ConfigManager config) {
        this.codeManager = codeManager;
        this.database = database;
        this.config = config;
        this.dateFmt = DateTimeFormatter.ofPattern(config.getDateFormat());
    }

    public void openMainGui(Player player, int page) {
        KulkaGui holder = new KulkaGui(KulkaGui.Type.MAIN);
        holder.set("page", page);

        List<Code> allCodes = new ArrayList<>(codeManager.getCodes());
        int perPage = 21;
        int size = config.guiInt("main.size", 54);

        Inventory inv = Bukkit.createInventory(holder, size,
                Msg.item(config.guiString("main.title")));
        holder.setInventory(inv);

        fillBorder(inv, size);

        int start = page * perPage;
        int slot = 0;

        for (int i = start; i < Math.min(start + perPage, allCodes.size()); i++) {
            Code code = allCodes.get(i);
            int row = slot / 7;
            int col = slot % 7;
            int pos = (row + 1) * 9 + col + 1;

            int uses = database.getTotalUsageCount(code.getName());
            boolean on = code.isEnabled();

            inv.setItem(pos, item(
                    on ? config.guiMaterial("main.code-item.material-enabled")
                       : config.guiMaterial("main.code-item.material-disabled"),
                    replace(config.guiString("main.code-item.name"), code, uses, on),
                    config.guiLore("main.code-item.lore",
                            "%code%", code.getName(),
                            "%status%", config.statusText(on),
                            "%uses%", String.valueOf(uses),
                            "%commands_count%", String.valueOf(code.getCommands().size()),
                            "%playtime%", playtimeLabel(code),
                            "%cooldown%", cooldownLabel(code),
                            "%ip_limit%", config.formatLimit(code.getMaxIpUses()))
            ));
            slot++;
        }

        int totalPages = Math.max(1, (int) Math.ceil((double) allCodes.size() / perPage));
        if (page > 0) {
            setConfigItem(inv, "main.prev-page");
        }
        if (page < totalPages - 1) {
            setConfigItem(inv, "main.next-page");
        }
        setConfigItem(inv, "main.new-code");

        player.openInventory(inv);
    }

    public void openCodeEditGui(Player player, String codeName) {
        Code code = codeManager.getCode(codeName);
        if (code == null) return;

        KulkaGui holder = new KulkaGui(KulkaGui.Type.CODE_EDIT);
        holder.set("code", code.getName());

        int size = config.guiInt("code-edit.size", 36);
        Inventory inv = Bukkit.createInventory(holder, size,
                Msg.item(config.guiReplace("code-edit.title", "%code%", code.getName())));
        holder.setInventory(inv);

        int uses = database.getTotalUsageCount(code.getName());
        int uniquePlayers = database.getUniquePlayersCount(code.getName());
        int uniqueIps = database.getUniqueIpsCount(code.getName());
        boolean on = code.isEnabled();

        String[] common = {
                "%code%", code.getName(),
                "%status%", config.statusText(on),
                "%uses%", String.valueOf(uses),
                "%max_uses%", config.formatLimit(code.getMaxUses()),
                "%commands_count%", String.valueOf(code.getCommands().size()),
                "%ip_limit%", config.formatLimit(code.getMaxIpUses()),
                "%player_limit%", config.formatLimit(code.getMaxPlayerUses()),
                "%playtime%", playtimeLabel(code),
                "%playtime_seconds%", Long.toString(code.getMinPlaytimeSeconds()),
                "%cooldown%", cooldownLabel(code),
                "%unique_players%", String.valueOf(uniquePlayers),
                "%unique_ips%", String.valueOf(uniqueIps),
                "%message%", truncate(code.getMessage())
        };

        setConfigItem(inv, "code-edit.info", common);

        inv.setItem(config.guiInt("code-edit.toggle.slot", 10), item(
                on ? config.guiMaterial("code-edit.toggle.material-enabled")
                   : config.guiMaterial("code-edit.toggle.material-disabled"),
                on ? config.guiString("code-edit.toggle.name-enabled")
                   : config.guiString("code-edit.toggle.name-disabled"),
                config.guiLore("code-edit.toggle.lore", common)
        ));

        setConfigItem(inv, "code-edit.commands", common);
        setConfigItem(inv, "code-edit.playtime", common);
        setConfigItem(inv, "code-edit.cooldown", common);
        setConfigItem(inv, "code-edit.ip-limit", common);
        setConfigItem(inv, "code-edit.max-uses", common);
        setConfigItem(inv, "code-edit.player-limit", common);
        setConfigItem(inv, "code-edit.message", common);
        setConfigItem(inv, "code-edit.stats", common);
        setConfigItem(inv, "code-edit.copy", common);
        setConfigItem(inv, "code-edit.back", common);
        setConfigItem(inv, "code-edit.reset", common);
        setConfigItem(inv, "code-edit.delete", common);

        player.openInventory(inv);
    }

    public void openCommandsGui(Player player, String codeName, int page) {
        Code code = codeManager.getCode(codeName);
        if (code == null) return;

        KulkaGui holder = new KulkaGui(KulkaGui.Type.COMMANDS);
        holder.set("code", code.getName());
        holder.set("page", page);

        List<String> commands = code.getCommands();
        int perPage = 21;
        int size = config.guiInt("commands.size", 54);

        Inventory inv = Bukkit.createInventory(holder, size,
                Msg.item(config.guiReplace("commands.title", "%code%", code.getName())));
        holder.setInventory(inv);

        fillBorder(inv, size);

        int start = page * perPage;
        int slot = 0;

        for (int i = start; i < Math.min(start + perPage, commands.size()); i++) {
            String cmd = commands.get(i);
            int row = slot / 7;
            int col = slot % 7;
            int pos = (row + 1) * 9 + col + 1;

            inv.setItem(pos, item(
                    config.guiMaterial("commands.command-item.material"),
                    config.guiReplace("commands.command-item.name",
                            "%command%", truncate(cmd, 28)),
                    config.guiLore("commands.command-item.lore",
                            "%command%", cmd)
            ));
            slot++;
        }

        int totalPages = Math.max(1, (int) Math.ceil((double) commands.size() / perPage));
        if (page > 0) {
            setConfigItem(inv, "commands.prev-page");
        }
        if (page < totalPages - 1) {
            setConfigItem(inv, "commands.next-page");
        }
        setConfigItem(inv, "commands.add-command");
        setConfigItem(inv, "commands.back");

        player.openInventory(inv);
    }

    public void openStatsGui(Player player, String codeName, int page) {
        Code code = codeManager.getCode(codeName);
        if (code == null) return;

        KulkaGui holder = new KulkaGui(KulkaGui.Type.STATS);
        holder.set("code", code.getName());
        holder.set("page", page);

        int size = config.guiInt("stats.size", 54);
        Inventory inv = Bukkit.createInventory(holder, size,
                Msg.item(config.guiReplace("stats.title", "%code%", code.getName())));
        holder.setInventory(inv);

        int totalUses = database.getTotalUsageCount(code.getName());
        int uniquePlayers = database.getUniquePlayersCount(code.getName());
        int uniqueIps = database.getUniqueIpsCount(code.getName());

        fillBorder(inv, size);

        String[] common = {
                "%uses%", String.valueOf(totalUses),
                "%unique_players%", String.valueOf(uniquePlayers),
                "%unique_ips%", String.valueOf(uniqueIps)
        };
        setConfigItem(inv, "stats.summary", common);

        int perPage = 21;
        List<UsageEntry> entries = database.getUsageEntries(codeName, perPage, page * perPage);
        int slot = 0;

        for (UsageEntry entry : entries) {
            int row = slot / 7;
            int col = slot % 7;
            int pos = (row + 1) * 9 + col + 1;

            inv.setItem(pos, item(
                    config.guiMaterial("stats.player-entry.material"),
                    config.guiReplace("stats.player-entry.name",
                            "%player_name%", entry.playerName()),
                    config.guiLore("stats.player-entry.lore",
                            "%player_name%", entry.playerName(),
                            "%ip%", entry.ipAddress(),
                            "%date%", entry.usedAt().format(dateFmt))
            ));
            slot++;
        }

        if (page > 0) {
            setConfigItem(inv, "stats.prev-page");
        }
        if (entries.size() == perPage) {
            setConfigItem(inv, "stats.next-page");
        }
        setConfigItem(inv, "stats.back");

        player.openInventory(inv);
    }

    private String cooldownLabel(Code code) {
        return code.getCooldownSeconds() == 0
                ? config.guiString("cooldown-disabled", "Wyłączone")
                : Playtime.format(code.getCooldownSeconds());
    }

    private String playtimeLabel(Code code) {
        return code.getMinPlaytimeSeconds() == 0
                ? config.guiString("playtime-disabled", "Brak")
                : Playtime.format(code.getMinPlaytimeSeconds());
    }

    private void setConfigItem(Inventory inv, String path, String... replacements) {
        int slot = config.guiInt(path + ".slot", -1);
        if (slot < 0) return;
        Material mat = config.guiMaterial(path + ".material");
        String name = config.guiString(path + ".name");
        List<String> lore = config.guiLore(path + ".lore");

        for (int i = 0; i < replacements.length - 1; i += 2) {
            name = name.replace(replacements[i], replacements[i + 1]);
        }
        List<String> replacedLore = new ArrayList<>(lore.size());
        for (String line : lore) {
            String replaced = line;
            for (int i = 0; i < replacements.length - 1; i += 2) {
                replaced = replaced.replace(replacements[i], replacements[i + 1]);
            }
            replacedLore.add(replaced);
        }

        inv.setItem(slot, item(mat, name, replacedLore));
    }

    private void fillBorder(Inventory inv, int size) {
        Material glassMat;
        try {
            glassMat = Material.valueOf(config.glassMaterial().toUpperCase());
        } catch (IllegalArgumentException e) {
            glassMat = Material.PURPLE_STAINED_GLASS_PANE;
        }
        ItemStack glass = glass(glassMat);
        for (int i = 0; i < 9; i++) inv.setItem(i, glass);
        for (int i = size - 9; i < size; i++) inv.setItem(i, glass);
        for (int r = 1; r <= 3; r++) {
            inv.setItem(r * 9, glass);
            inv.setItem(r * 9 + 8, glass);
        }
        for (int i = size - 18; i < size - 9; i++) inv.setItem(i, glass);
    }

    private ItemStack glass(Material material) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Msg.item(config.glassName()));
        meta.setHideTooltip(true);
        stack.setItemMeta(meta);
        return stack;
    }

    private ItemStack item(Material material, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Msg.item(name));
        if (!lore.isEmpty()) {
            List<Component> components = new ArrayList<>();
            for (String line : lore) {
                components.add(Msg.item(line));
            }
            meta.lore(components);
        }
        stack.setItemMeta(meta);
        return stack;
    }

    private ItemStack item(Material material, String name, String... lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Msg.item(name));
        if (lore.length > 0) {
            List<Component> components = new ArrayList<>();
            for (String line : lore) {
                components.add(Msg.item(line));
            }
            meta.lore(components);
        }
        stack.setItemMeta(meta);
        return stack;
    }

    private String replace(String text, Code code, int uses, boolean on) {
        return text
                .replace("%code%", code.getName())
                .replace("%status%", config.statusText(on))
                .replace("%uses%", String.valueOf(uses))
                .replace("%commands_count%", String.valueOf(code.getCommands().size()));
    }

    private String truncate(String text) {
        int max = config.maxLoreLength();
        return text.length() > max ? text.substring(0, max) + "..." : text;
    }

    private String truncate(String text, int max) {
        return text.length() > max ? text.substring(0, max) + "..." : text;
    }
}
