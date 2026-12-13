package xyz.kulka.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.kulka.gui.GuiManager;
import xyz.kulka.util.Msg;

import java.util.Collections;
import java.util.List;

public class AkodCommand extends Command {

    private final GuiManager guiManager;

    public AkodCommand(GuiManager guiManager) {
        super("akod");
        setDescription("Panel admina kodów");
        setUsage("/akod");
        setPermission("kulkakody.admin");
        this.guiManager = guiManager;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            Msg.send(sender, "only-players");
            return true;
        }

        if (!player.hasPermission("kulkakody.admin")) {
            Msg.send(player, "no-permission");
            return true;
        }

        guiManager.openMainGui(player, 0);
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return Collections.emptyList();
    }
}
