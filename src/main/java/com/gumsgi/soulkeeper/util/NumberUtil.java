package com.gumsgi.soulkeeper.util;

public final class NumberUtil {

    private NumberUtil() {
        // Utility class
    }

    public static Integer parsePositiveInt(String input) {
        try {
            int value = Integer.parseInt(input);
            return value > 0 ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
