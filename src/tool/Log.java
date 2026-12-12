package tool;

public final class Log {
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String LIGHT_GRAY   = "\u001B[90m";
    public static final String LIGHT_RED    = "\u001B[91m";
    public static final String LIGHT_GREEN  = "\u001B[92m";
    public static final String LIGHT_YELLOW = "\u001B[93m";
    public static final String LIGHT_BLUE   = "\u001B[94m";
    public static final String LIGHT_PURPLE = "\u001B[95m";

    public static String color(String color, String text) {
        return color + text + RESET;
    }

    public static String satisfaction(double score, String text) {
        if (score < 60) return color(LIGHT_RED, text);
        if (score < 80) return color(LIGHT_YELLOW, text);
        return color(LIGHT_GREEN, text);
    }

    public static void heading(String title) {
        println(CYAN, "=== " + title + " ===");
    }

    public static void option(int number, String label) {
        println(number == 0 ? LIGHT_GRAY : LIGHT_BLUE, number + ". " + label);
    }

    public static void prompt(String message) {
        print(LIGHT_YELLOW, message);
    }

    public static void success(String message) {
        println(LIGHT_GREEN, message);
    }

    public static void error(String message) {
        println(LIGHT_RED, message);
    }

    // General helper methods
    public static void clear() {
        Log.println("\n".repeat(50));
    }

    public static void println() {
        System.out.println();
    }

    public static void println(String message) {
        System.out.println(message);
    }

    public static void print(String message) {
        System.out.print(message);
    }

    public static void println(String color, String message) {
        System.out.println(color(color, message));
    }

    public static void print(String color, String message) {
        System.out.print(color(color, message));
    }
}
