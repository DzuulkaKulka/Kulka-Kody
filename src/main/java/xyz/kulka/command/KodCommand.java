package xyz.kulka.command;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.kulka.code.Code;
import xyz.kulka.code.CodeManager;
import xyz.kulka.code.PlayerPlaytime;
import xyz.kulka.util.Playtime;
import xyz.kulka.database.DatabaseManager;
import xyz.kulka.util.Msg;

import java.net.InetSocketAddress;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.util.Collections;
import java.util.List;

public class KodCommand extends Command {

    private final CodeManager codeManager;
    private final DatabaseManager database;

    public KodCommand(CodeManager codeManager, DatabaseManager database) {
        super("kod");
        setDescription("Użyj kodu");
        setUsage("/kod <kod>");
        this.codeManager = codeManager;
        this.database = database;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            Msg.send(sender, "only-players");
            return true;
        }

        if (!player.hasPermission("kulkakody.use")) {
            Msg.send(player, "no-permission");
            return true;
        }

        if (args.length != 1) {
            Msg.send(player, "usage");
            return true;
        }

        String codeName = args[0];
        Code code = codeManager.getCode(codeName);

        if (code == null) {
            Msg.send(player, "code-not-found", "%code%", codeName);
            return true;
        }

        if (!code.isEnabled()) {
            Msg.send(player, "code-disabled");
            return true;
        }

        if (code.getMaxUses() != -1) {
            int totalUses = database.getTotalUsageCount(code.getName());
            if (totalUses >= code.getMaxUses()) {
                Msg.send(player, "code-max-uses");
                return true;
            }
        }

        String uuid = player.getUniqueId().toString();
        InetSocketAddress address = player.getAddress();
        String ip = address != null ? address.getAddress().getHostAddress() : "unknown";
        long cooldown = code.getCooldownSeconds();
        if (cooldown > 0) {
            try {
                long remaining = database.remainingCooldown(code.getName(), uuid, ip, code.getMaxIpUses(), cooldown);
                if (remaining > 0) {
                    Msg.send(player, "code-cooldown", "%code%", code.getName(),
                            "%remaining%", Playtime.format(remaining));
                    return true;
                }
            } catch (SQLException | DateTimeException e) {
                e.printStackTrace();
                Msg.send(player, "usage-error");
                return true;
            }
        }
        if (code.getMaxPlayerUses() == 0 || (cooldown == 0 && code.getMaxPlayerUses() != -1
                && database.getPlayerUsageCount(uuid, code.getName()) >= code.getMaxPlayerUses())) {
            Msg.send(player, "code-already-used");
            return true;
        }
        if (code.getMaxIpUses() == 0 || (cooldown == 0 && code.getMaxIpUses() != -1
                && database.getIpUsageCount(ip, code.getName()) >= code.getMaxIpUses())) {
            Msg.send(player, "code-ip-limit");
            return true;
        }

        long required = code.getMinPlaytimeSeconds();
        if (required > 0) {
            long played = PlayerPlaytime.seconds(player);
            if (played < required) {
                Msg.send(player, "playtime-required", "%code%", code.getName(),
                        "%required%", Playtime.format(required),
                        "%played%", Playtime.format(played),
                        "%remaining%", Playtime.format(required - played));
                return true;
            }
        }

        try {
            database.recordUsage(uuid, player.getName(), code.getName(), ip);
        } catch (SQLException e) {
            e.printStackTrace();
            Msg.send(player, "usage-error");
            return true;
        }

        for (String cmd : code.getCommands()) {
            String parsed = cmd.replace("%player%", player.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsed);
        }

        Msg.sendRaw(player, code.getMessage(), "%code%", code.getName(), "%player%", player.getName());
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return Collections.emptyList();
    }
}
