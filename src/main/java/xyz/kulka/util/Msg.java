package xyz.kulka.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import xyz.kulka.config.ConfigManager;

public final class Msg {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static ConfigManager config;

    private Msg() {}

    public static void init(ConfigManager cfg) {
        config = cfg;
    }

    public static Component parse(String miniMessage) {
        return MM.deserialize(miniMessage);
    }

    public static Component parse(String miniMessage, String... placeholders) {
        String result = miniMessage;
        for (int i = 0; i < placeholders.length - 1; i += 2) {
            result = result.replace(placeholders[i], placeholders[i + 1]);
        }
        return MM.deserialize(result);
    }

    public static void send(CommandSender sender, String messageKey, String... placeholders) {
        String prefix = config.getPrefix();
        String message = config.getMessage(messageKey);
        sender.sendMessage(parse(prefix + message, placeholders));
    }

    public static void sendRaw(CommandSender sender, String miniMessage, String... placeholders) {
        sender.sendMessage(parse(miniMessage, placeholders));
    }

    public static Component item(String miniMessage) {
        return MM.deserialize("<!italic>" + miniMessage);
    }
}
