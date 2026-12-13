package xyz.kulka.util;

import java.util.Locale;
import java.util.StringJoiner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Playtime {
    private static final String UNITS = "wdhms";
    private static final long[] SECONDS = {604800, 86400, 3600, 60, 1};
    private static final Pattern PART = Pattern.compile("\\G(\\d+)\\s*([wdhms])\\s*");

    private Playtime() {}

    public static long parse(String input) {
        String text = input.strip().toLowerCase(Locale.ROOT);
        if (text.matches("\\d+")) return Long.parseLong(text);

        Matcher parts = PART.matcher(text);
        int end = 0;
        long total = 0;
        while (parts.find()) {
            long amount = Long.parseLong(parts.group(1));
            long unit = SECONDS[UNITS.indexOf(parts.group(2))];
            total = Math.addExact(total, Math.multiplyExact(amount, unit));
            end = parts.end();
        }
        if (end == 0 || end != text.length()) throw new IllegalArgumentException("Invalid duration");
        return total;
    }

    public static String format(long seconds) {
        if (seconds == 0) return "0s";
        StringJoiner result = new StringJoiner(" ");
        for (int i = 0; i < SECONDS.length; i++) {
            long amount = seconds / SECONDS[i];
            if (amount > 0) result.add(Long.toString(amount) + UNITS.charAt(i));
            seconds %= SECONDS[i];
        }
        return result.toString();
    }
}
