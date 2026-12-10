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
        System.out.println(color + message + RESET);
    }

    public static void print(String color, String message) {
        System.out.print(color + message + RESET);
    }

    // Convenience methods for quick printing
    public static void red(String message) {
        println(RED, message);
    }

    public static void green(String message) {
        println(GREEN, message);
    }

    public static void yellow(String message) {
        println(YELLOW, message);
    }

    public static void blue(String message) {
        println(BLUE, message);
    }

    public static void purple(String message) {
        println(PURPLE, message);
    }

    public static void cyan(String message) {
        println(CYAN, message);
    }
}
