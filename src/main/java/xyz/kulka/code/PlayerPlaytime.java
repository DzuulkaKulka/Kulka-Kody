package xyz.kulka.code;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import xyz.kulka.util.Playtime;

public final class PlayerPlaytime {
    private static final String PLACEHOLDER = "%statistic_time_played%";

    private PlayerPlaytime() {}

    public static long seconds(Player player) {
        if (player.getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            try {
                String value = PlaceholderAPI.setPlaceholders(player, PLACEHOLDER);
                if (value != null && !value.isBlank() && !value.equals(PLACEHOLDER)) {
                    return Playtime.parse(value);
                }
            } catch (RuntimeException | LinkageError ignored) {
                // Fall back to the same statistic used by the Statistic expansion.
            }
        }
        return Math.max(0, player.getStatistic(Statistic.PLAY_ONE_MINUTE) / 20);
    }
}
