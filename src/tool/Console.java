package tool;

import java.util.Scanner;

public final class Console {
    private static final Scanner console = new Scanner(System.in);

    private Console() {}

    public static String nextLine() {
        return console.nextLine();
    }

    public static void pass() {
        Log.println(Log.LIGHT_GRAY, "<Press Enter to Proceed>");
        nextLine();
    }

    // Length 3-10, starting with a letter, only contains letters, digits, or underscores
    public static String readName() {
        String name = console.nextLine().trim();
        if (!name.matches("^[A-Za-z][A-Za-z0-9_]{2,9}$")) {
            return null;
        }
        return name;
    }

    public static int readChoice() {
        try {
            return Integer.parseInt(console.nextLine().trim());
        } catch (Exception e) {
            return -1;
        }
    }
}
