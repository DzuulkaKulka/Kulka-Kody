package xyz.kulka.database;

import java.time.LocalDateTime;

public record UsageEntry(String playerUuid, String playerName, String codeName, String ipAddress, LocalDateTime usedAt) {}
