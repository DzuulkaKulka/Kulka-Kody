package xyz.kulka.util;

import java.util.Map;

public final class SmallCaps {

    private static final Map<Character, Character> MAP = Map.ofEntries(
            Map.entry('a', 'ᴀ'), Map.entry('b', 'ʙ'), Map.entry('c', 'ᴄ'),
            Map.entry('d', 'ᴅ'), Map.entry('e', 'ᴇ'), Map.entry('f', 'ꜰ'),
            Map.entry('g', 'ɢ'), Map.entry('h', 'ʜ'), Map.entry('i', 'ɪ'),
            Map.entry('j', 'ᴊ'), Map.entry('k', 'ᴋ'), Map.entry('l', 'ʟ'),
            Map.entry('m', 'ᴍ'), Map.entry('n', 'ɴ'), Map.entry('o', 'ᴏ'),
            Map.entry('p', 'ᴘ'), Map.entry('q', 'ǫ'), Map.entry('r', 'ʀ'),
            Map.entry('s', 'ꜱ'), Map.entry('t', 'ᴛ'), Map.entry('u', 'ᴜ'),
            Map.entry('v', 'ᴠ'), Map.entry('w', 'ᴡ'), Map.entry('x', 'x'),
            Map.entry('y', 'ʏ'), Map.entry('z', 'ᴢ'),
            Map.entry('ą', 'ᴀ'), Map.entry('ć', 'ᴄ'), Map.entry('ę', 'ᴇ'),
            Map.entry('ł', 'ʟ'), Map.entry('ń', 'ɴ'), Map.entry('ó', 'ᴏ'),
            Map.entry('ś', 'ꜱ'), Map.entry('ź', 'ᴢ'), Map.entry('ż', 'ᴢ')
    );

    private SmallCaps() {}

    public static String convert(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            char lower = Character.toLowerCase(c);
            sb.append(MAP.getOrDefault(lower, c));
        }
        return sb.toString();
    }
}
