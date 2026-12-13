package xyz.kulka;

import org.bukkit.plugin.java.JavaPlugin;
import xyz.kulka.code.CodeManager;
import xyz.kulka.command.AkodCommand;
import xyz.kulka.command.KodCommand;
import xyz.kulka.config.ConfigManager;
import xyz.kulka.database.DatabaseManager;
import xyz.kulka.gui.GuiListener;
import xyz.kulka.gui.GuiManager;
import xyz.kulka.update.UpdateChecker;
import xyz.kulka.util.Msg;

import java.sql.SQLException;

public final class KulkaKody extends JavaPlugin {

    private DatabaseManager database;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        ConfigManager config = new ConfigManager(this);
        config.load();
        Msg.init(config);

        CodeManager codeManager = new CodeManager(this, config);
        codeManager.load();

        database = new DatabaseManager(this);
        try {
            database.initialize();
        } catch (SQLException e) {
            getLogger().severe("Nie można zainicjalizować bazy danych!");
            e.printStackTrace();
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        GuiManager guiManager = new GuiManager(codeManager, database, config);
        getServer().getPluginManager().registerEvents(
                new GuiListener(this, codeManager, database, guiManager, config), this);

        getServer().getCommandMap().register("kulkakody", new KodCommand(codeManager, database));
        getServer().getCommandMap().register("kulkakody", new AkodCommand(guiManager));

        if (getConfig().getBoolean("check-for-updates", true)) {
            new UpdateChecker(this).start();
        }

        getLogger().info("Kulka-Kody włączony!");
    }

    @Override
    public void onDisable() {
        if (database != null) {
            database.close();
        }
    }
}
