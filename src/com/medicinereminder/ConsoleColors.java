package com.medicinereminder;

public final class ConsoleColors {

    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";

    public static final String WHITE = "\u001B[97m";
    public static final String GREEN = "\u001B[32m";
    public static final String BRIGHT_GREEN = "\u001B[92m";
    public static final String DARK_GREEN = "\u001B[38;5;22m";

    public static final String BG_GREEN = "\u001B[42m";
    public static final String BG_DARK_GREEN = "\u001B[48;5;22m";
    public static final String BG_GREEN_WHITE = BG_GREEN + WHITE + BOLD;

    private ConsoleColors() {
    }

    public static String banner(String text) {
        return BG_GREEN_WHITE + " " + text + " " + RESET;
    }

    public static String title(String text) {
        return BRIGHT_GREEN + BOLD + text + RESET;
    }

    public static String label(String text) {
        return GREEN + text + RESET;
    }

    public static String body(String text) {
        return WHITE + text + RESET;
    }

    public static String success(String text) {
        return BRIGHT_GREEN + BOLD + text + RESET;
    }

    public static String error(String text) {
        return "\u001B[91m" + text + RESET;
    }

    public static String menuOption(int number, String text) {
        return GREEN + BOLD + "  [" + number + "] " + RESET + WHITE + text + RESET;
    }

    public static String boxLine(int width) {
        return GREEN + repeat("\u2550", Math.max(0, width)) + RESET;
    }

    public static String boxRow(String content, int width) {
        int visibleLength = visibleLength(content);
        int padding = Math.max(0, width - visibleLength - 2);
        return GREEN + "\u2551 " + RESET + content + repeat(" ", padding) + GREEN + " \u2551" + RESET;
    }

    private static String repeat(String value, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(value);
        }
        return sb.toString();
    }

    public static int visibleLength(String text) {
        return text.replaceAll("\u001B\\[[0-9;]*m", "").length();
    }
}
