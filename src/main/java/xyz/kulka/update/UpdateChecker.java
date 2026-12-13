package xyz.kulka.update;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;
import xyz.kulka.util.Msg;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.regex.Pattern;

public final class UpdateChecker implements Listener {
    private static final URI VERSION_FILE = URI.create(
            "https://raw.githubusercontent.com/DzuulkaKulka/Kulka-Kody/master/version.txt");
    private static final long INTERVAL = 6L * 60 * 60 * 20;
    private static final Pattern VERSION = Pattern.compile("[0-9]{1,9}\\.[0-9]{1,9}\\.[0-9]{1,9}");

    private final Plugin plugin;
    private final String current;
    private String available;

    public UpdateChecker(Plugin plugin) {
        this.plugin = plugin;
        this.current = plugin.getPluginMeta().getVersion();
    }

    public void start() {
        var server = plugin.getServer();
        server.getPluginManager().registerEvents(this, plugin);
        var scheduler = server.getScheduler();
        scheduler.runTaskTimerAsynchronously(plugin, () -> {
            try {
                String latest = fetchVersion();
                if (plugin.isEnabled()) {
                    scheduler.runTask(plugin, () -> acceptVersion(latest));
                }
            } catch (IOException e) {
                plugin.getLogger().warning("Nie udało się sprawdzić wersji na GitHubie: " + e.getMessage());
            }
        }, 20L, INTERVAL);
    }

    private static String fetchVersion() throws IOException {
        var connection = (HttpURLConnection) VERSION_FILE.toURL().openConnection();
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        connection.setInstanceFollowRedirects(false);
        try {
            int status = connection.getResponseCode();
            if (status != 200) throw new IOException("version.txt HTTP " + status);
            try (var input = connection.getInputStream()) {
                byte[] data = input.readNBytes(65);
                String value = new String(data, StandardCharsets.UTF_8).strip();
                if (data.length > 64 || !VERSION.matcher(value).matches()) {
                    throw new IOException("Niepoprawny format version.txt");
                }
                return value;
            }
        } finally {
            connection.disconnect();
        }
    }

    static boolean isNewer(String latest, String current) {
        if (!VERSION.matcher(latest).matches() || !VERSION.matcher(current).matches()) return false;
        int[] remote = Arrays.stream(latest.split("\\.")).mapToInt(Integer::parseInt).toArray();
        int[] local = Arrays.stream(current.split("\\.")).mapToInt(Integer::parseInt).toArray();
        return Arrays.compare(remote, local) > 0;
    }

    private void acceptVersion(String latest) {
        if (latest.equals(available)) return;
        available = isNewer(latest, current) ? latest : null;
        if (available != null) {
            plugin.getServer().getOnlinePlayers().forEach(this::notifyAdmin);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        notifyAdmin(event.getPlayer());
    }

    private void notifyAdmin(Player player) {
        if (available != null && player.hasPermission("kulkakody.admin")) {
            Msg.send(player, "update-available", "%current%", current, "%latest%", available);
        }
    }
}
