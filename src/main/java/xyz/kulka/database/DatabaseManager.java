package xyz.kulka.database;

import org.bukkit.plugin.Plugin;

import java.io.File;
import java.sql.*;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoField;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    private Connection connection;
    private final File dbFile;

    public DatabaseManager(Plugin plugin) {
        this.dbFile = new File(plugin.getDataFolder(), "data.db");
    }

    public void initialize() throws SQLException {
        dbFile.getParentFile().mkdirs();
        connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS code_usage (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        player_uuid TEXT NOT NULL,
                        player_name TEXT NOT NULL,
                        code_name TEXT NOT NULL,
                        ip_address TEXT NOT NULL,
                        used_at TEXT NOT NULL
                    )
                    """);
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_code_player ON code_usage(code_name, player_uuid)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_code_ip ON code_usage(code_name, ip_address)");
        }
    }

    public void recordUsage(String uuid, String name, String codeName, String ip) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO code_usage (player_uuid, player_name, code_name, ip_address, used_at) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, uuid);
            ps.setString(2, name);
            ps.setString(3, codeName.toLowerCase());
            ps.setString(4, ip);
            ps.setString(5, OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
            ps.executeUpdate();
        }
    }

    public long remainingCooldown(String codeName, String uuid, String ip, int ipLimit, long seconds) throws SQLException {
        Instant now = Instant.now();
        long playerWait = remainingTime("player_uuid", codeName, uuid, 1, seconds, now);
        if (ipLimit <= 0) return playerWait;
        long ipWait = remainingTime("ip_address", codeName, ip, ipLimit, seconds, now);
        return Math.max(playerWait, ipWait);
    }

    // The Nth most recent claim determines when the next slot becomes available.
    private long remainingTime(String column, String codeName, String key, int limit, long seconds, Instant now)
            throws SQLException {
        String sql = "SELECT used_at FROM code_usage WHERE code_name = ? AND " + column
                + " = ? ORDER BY id DESC LIMIT 1 OFFSET ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, codeName.toLowerCase());
            ps.setString(2, key);
            ps.setInt(3, limit - 1);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return 0;
                var timestamp = DateTimeFormatter.ISO_DATE_TIME.parse(rs.getString(1));
                // Versions before 0.4 stored local server time without an offset.
                Instant used = timestamp.isSupported(ChronoField.OFFSET_SECONDS)
                        ? Instant.from(timestamp)
                        : LocalDateTime.from(timestamp).atZone(ZoneId.systemDefault()).toInstant();
                long elapsed = Math.max(0, Duration.between(used, now).getSeconds());
                return Math.max(0, seconds - elapsed);
            }
        }
    }

    public int getPlayerUsageCount(String uuid, String codeName) {
        return queryCount("SELECT COUNT(*) FROM code_usage WHERE player_uuid = ? AND code_name = ?",
                uuid, codeName.toLowerCase());
    }

    public int getIpUsageCount(String ip, String codeName) {
        return queryCount("SELECT COUNT(*) FROM code_usage WHERE ip_address = ? AND code_name = ?",
                ip, codeName.toLowerCase());
    }

    public int getTotalUsageCount(String codeName) {
        return queryCount("SELECT COUNT(*) FROM code_usage WHERE code_name = ?",
                codeName.toLowerCase());
    }

    public int getUniquePlayersCount(String codeName) {
        return queryCount("SELECT COUNT(DISTINCT player_uuid) FROM code_usage WHERE code_name = ?",
                codeName.toLowerCase());
    }

    public int getUniqueIpsCount(String codeName) {
        return queryCount("SELECT COUNT(DISTINCT ip_address) FROM code_usage WHERE code_name = ?",
                codeName.toLowerCase());
    }

    public List<UsageEntry> getUsageEntries(String codeName, int limit, int offset) {
        List<UsageEntry> entries = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT player_uuid, player_name, code_name, ip_address, used_at FROM code_usage WHERE code_name = ? ORDER BY id DESC LIMIT ? OFFSET ?")) {
            ps.setString(1, codeName.toLowerCase());
            ps.setInt(2, limit);
            ps.setInt(3, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                entries.add(new UsageEntry(
                        rs.getString("player_uuid"),
                        rs.getString("player_name"),
                        rs.getString("code_name"),
                        rs.getString("ip_address"),
                        LocalDateTime.parse(rs.getString("used_at"), DateTimeFormatter.ISO_DATE_TIME)
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entries;
    }

    public void deleteUsage(String codeName) {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM code_usage WHERE code_name = ?")) {
            ps.setString(1, codeName.toLowerCase());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private int queryCount(String sql, String... params) {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
