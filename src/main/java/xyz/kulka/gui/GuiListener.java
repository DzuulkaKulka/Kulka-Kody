package xyz.kulka.gui;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import xyz.kulka.KulkaKody;
import xyz.kulka.code.Code;
import xyz.kulka.code.CodeManager;
import xyz.kulka.config.ConfigManager;
import xyz.kulka.database.DatabaseManager;
import xyz.kulka.util.Msg;
import xyz.kulka.util.Playtime;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.LongConsumer;

public class GuiListener implements Listener {

    private final KulkaKody plugin;
    private final CodeManager codeManager;
    private final DatabaseManager database;
    private final GuiManager guiManager;
    private final ConfigManager config;
    private final Map<UUID, PendingInput> pendingInputs = new HashMap<>();

    public GuiListener(KulkaKody plugin, CodeManager codeManager, DatabaseManager database,
                       GuiManager guiManager, ConfigManager config) {
        this.plugin = plugin;
        this.codeManager = codeManager;
        this.database = database;
        this.guiManager = guiManager;
        this.config = config;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory inv = event.getInventory();
        if (!(inv.getHolder() instanceof KulkaGui gui)) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getCurrentItem() == null) return;

        int slot = event.getRawSlot();
        if (slot < 0 || slot >= inv.getSize()) return;

        switch (gui.getType()) {
            case MAIN -> handleMain(player, gui, slot, inv.getSize());
            case CODE_EDIT -> handleCodeEdit(player, gui, slot, event.getClick());
            case COMMANDS -> handleCommands(player, gui, slot, inv.getSize());
            case STATS -> handleStats(player, gui, slot);
        }
    }

    private void handleMain(Player player, KulkaGui gui, int slot, int invSize) {
        int page = gui.getInt("page");

        if (slot == config.guiInt("main.new-code.slot", 49)) {
            player.closeInventory();
            awaitInput(player, "code-create", null, input -> {
                if (codeManager.exists(input)) {
                    Msg.send(player, "code-exists", "%code%", input);
                    guiManager.openMainGui(player, page);
                    return;
                }
                codeManager.addCode(codeManager.createCode(input));
                Msg.sendRaw(player, config.getMessage("code-created"), "%code%", input);
                guiManager.openCodeEditGui(player, input);
            });
            return;
        }

        if (slot == config.guiInt("main.prev-page.slot", 48) && page > 0) {
            guiManager.openMainGui(player, page - 1);
            return;
        }
        if (slot == config.guiInt("main.next-page.slot", 50)) {
            guiManager.openMainGui(player, page + 1);
            return;
        }

        int row = slot / 9 - 1;
        int col = slot % 9 - 1;
        if (row >= 0 && row < 3 && col >= 0 && col < 7) {
            int index = page * 21 + row * 7 + col;
            var codes = new ArrayList<>(codeManager.getCodes());
            if (index < codes.size()) {
                guiManager.openCodeEditGui(player, codes.get(index).getName());
            }
        }
    }

    private void handleCodeEdit(Player player, KulkaGui gui, int slot, ClickType click) {
        String codeName = gui.getString("code");
        Code code = codeManager.getCode(codeName);
        if (code == null) return;

        if (slot == config.guiInt("code-edit.toggle.slot", 10)) {
            code.setEnabled(!code.isEnabled());
            codeManager.save();
            guiManager.openCodeEditGui(player, codeName);
        } else if (slot == config.guiInt("code-edit.commands.slot", 12)) {
            guiManager.openCommandsGui(player, codeName, 0);
        } else if (slot == config.guiInt("code-edit.playtime.slot", 13)
                || slot == config.guiInt("code-edit.cooldown.slot", 22)) {
            boolean cooldown = slot == config.guiInt("code-edit.cooldown.slot", 22);
            LongConsumer setter = cooldown ? code::setCooldownSeconds : code::setMinPlaytimeSeconds;
            if (click.isRightClick()) {
                setter.accept(0);
                codeManager.save();
                guiManager.openCodeEditGui(player, codeName);
            } else if (click.isLeftClick()) {
                player.closeInventory();
                awaitInput(player, cooldown ? "cooldown" : "playtime", codeName, input -> {
                    try {
                        setter.accept(Playtime.parse(input));
                        codeManager.save();
                    } catch (IllegalArgumentException | ArithmeticException e) {
                        Msg.sendRaw(player, config.getMessage("invalid-playtime"));
                    }
                    guiManager.openCodeEditGui(player, codeName);
                });
            }
        } else if (slot == config.guiInt("code-edit.ip-limit.slot", 14)) {
            if (click.isRightClick()) {
                code.setMaxIpUses(-1);
                codeManager.save();
                guiManager.openCodeEditGui(player, codeName);
            } else {
                player.closeInventory();
                awaitInput(player, "ip-limit", codeName, input -> {
                    try {
                        code.setMaxIpUses(Integer.parseInt(input));
                        codeManager.save();
                    } catch (NumberFormatException e) {
                        Msg.sendRaw(player, config.getMessage("invalid-number"));
                    }
                    guiManager.openCodeEditGui(player, codeName);
                });
            }
        } else if (slot == config.guiInt("code-edit.max-uses.slot", 16)) {
            player.closeInventory();
            awaitInput(player, "max-uses", codeName, input -> {
                try {
                    code.setMaxUses(Integer.parseInt(input));
                    codeManager.save();
                } catch (NumberFormatException e) {
                    Msg.sendRaw(player, config.getMessage("invalid-number"));
                }
                guiManager.openCodeEditGui(player, codeName);
            });
        } else if (slot == config.guiInt("code-edit.player-limit.slot", 19)) {
            player.closeInventory();
            awaitInput(player, "max-player-uses", codeName, input -> {
                try {
                    code.setMaxPlayerUses(Integer.parseInt(input));
                    codeManager.save();
                } catch (NumberFormatException e) {
                    Msg.sendRaw(player, config.getMessage("invalid-number"));
                }
                guiManager.openCodeEditGui(player, codeName);
            });
        } else if (slot == config.guiInt("code-edit.stats.slot", 23)) {
            guiManager.openStatsGui(player, codeName, 0);
        } else if (slot == config.guiInt("code-edit.message.slot", 21)) {
            player.closeInventory();
            Msg.sendRaw(player, config.getMessage("current-message"));
            Msg.sendRaw(player, "<white>" + code.getMessage());
            awaitInput(player, "message", codeName, input -> {
                code.setMessage(input);
                codeManager.save();
                guiManager.openCodeEditGui(player, codeName);
            });
        } else if (slot == config.guiInt("code-edit.copy.slot", 25)) {
            player.closeInventory();
            awaitInput(player, "copy-name", codeName, input -> {
                if (codeManager.exists(input)) {
                    Msg.sendRaw(player, config.getMessage("code-copy-exists"));
                    guiManager.openCodeEditGui(player, codeName);
                    return;
                }
                Code copy = codeManager.createCode(input);
                copy.setCommands(new ArrayList<>(code.getCommands()));
                copy.setMaxUses(code.getMaxUses());
                copy.setMaxPlayerUses(code.getMaxPlayerUses());
                copy.setMaxIpUses(code.getMaxIpUses());
                copy.setMinPlaytimeSeconds(code.getMinPlaytimeSeconds());
                copy.setCooldownSeconds(code.getCooldownSeconds());
                copy.setEnabled(code.isEnabled());
                copy.setMessage(code.getMessage());
                codeManager.addCode(copy);
                Msg.sendRaw(player, config.getMessage("code-copied"), "%code%", input);
                guiManager.openCodeEditGui(player, input);
            });
        } else if (slot == config.guiInt("code-edit.reset.slot", 31)) {
            if (click.isShiftClick()) {
                database.deleteUsage(codeName);
                Msg.sendRaw(player, config.getMessage("code-usage-reset"), "%code%", codeName);
                guiManager.openCodeEditGui(player, codeName);
            }
        } else if (slot == config.guiInt("code-edit.delete.slot", 35)) {
            if (click.isShiftClick()) {
                database.deleteUsage(codeName);
                codeManager.removeCode(codeName);
                Msg.sendRaw(player, config.getMessage("code-deleted"), "%code%", codeName);
                guiManager.openMainGui(player, 0);
            }
        } else if (slot == config.guiInt("code-edit.back.slot", 27)) {
            guiManager.openMainGui(player, 0);
        }
    }

    private void handleCommands(Player player, KulkaGui gui, int slot, int invSize) {
        String codeName = gui.getString("code");
        Code code = codeManager.getCode(codeName);
        if (code == null) return;
        int page = gui.getInt("page");

        if (slot == config.guiInt("commands.add-command.slot", 49)) {
            player.closeInventory();
            awaitInput(player, "add-command", codeName, input -> {
                code.getCommands().add(input);
                codeManager.save();
                Msg.sendRaw(player, config.getMessage("command-added"), "%command%", input);
                guiManager.openCommandsGui(player, codeName, page);
            });
            return;
        }

        if (slot == config.guiInt("commands.back.slot", 45)) {
            guiManager.openCodeEditGui(player, codeName);
            return;
        }

        if (slot == config.guiInt("commands.prev-page.slot", 48) && page > 0) {
            guiManager.openCommandsGui(player, codeName, page - 1);
            return;
        }
        if (slot == config.guiInt("commands.next-page.slot", 50)) {
            guiManager.openCommandsGui(player, codeName, page + 1);
            return;
        }

        int row = slot / 9 - 1;
        int col = slot % 9 - 1;
        if (row >= 0 && row < 3 && col >= 0 && col < 7) {
            int index = page * 21 + row * 7 + col;
            if (index < code.getCommands().size()) {
                String removed = code.getCommands().remove(index);
                codeManager.save();
                Msg.sendRaw(player, config.getMessage("command-removed"), "%command%", removed);
                guiManager.openCommandsGui(player, codeName, page);
            }
        }
    }

    private void handleStats(Player player, KulkaGui gui, int slot) {
        String codeName = gui.getString("code");
        int page = gui.getInt("page");

        if (slot == config.guiInt("stats.back.slot", 45)) {
            guiManager.openCodeEditGui(player, codeName);
            return;
        }
        if (slot == config.guiInt("stats.prev-page.slot", 48) && page > 0) {
            guiManager.openStatsGui(player, codeName, page - 1);
            return;
        }
        if (slot == config.guiInt("stats.next-page.slot", 50)) {
            guiManager.openStatsGui(player, codeName, page + 1);
        }
    }

    private void awaitInput(Player player, String type, String codeName, Consumer<String> callback) {
        pendingInputs.put(player.getUniqueId(), new PendingInput(type, codeName, callback));
        Msg.sendRaw(player, "");
        Msg.sendRaw(player, "<gray>" + config.getInputPrompt(type));
        Msg.sendRaw(player, config.getCancelHint());
        Msg.sendRaw(player, "");
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        PendingInput input = pendingInputs.remove(event.getPlayer().getUniqueId());
        if (input == null) return;

        event.setCancelled(true);
        String message = PlainTextComponentSerializer.plainText().serialize(event.message());

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (message.equalsIgnoreCase(config.getCancelWord())) {
                Msg.sendRaw(event.getPlayer(), config.getMessage("cancelled"));
                if (input.codeName() != null) {
                    guiManager.openCodeEditGui(event.getPlayer(), input.codeName());
                } else {
                    guiManager.openMainGui(event.getPlayer(), 0);
                }
                return;
            }
            input.callback().accept(message);
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        pendingInputs.remove(event.getPlayer().getUniqueId());
    }

    private record PendingInput(String type, String codeName, Consumer<String> callback) {}
}
