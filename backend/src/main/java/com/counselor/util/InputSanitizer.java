package com.counselor.util;

public final class InputSanitizer {
    private InputSanitizer() {
    }

    public static String text(String value) {
        if (value == null) {
            return null;
        }
        return value.trim()
                .replace("<", "＜")
                .replace(">", "＞")
                .replace("\"", "＂")
                .replace("'", "＇");
    }

    public static String limit(String value, int maxLength) {
        String text = text(value);
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength);
    }
}
