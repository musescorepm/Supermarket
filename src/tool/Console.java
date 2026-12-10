package tool;

import java.util.Scanner;

public final class Console {
    private static final Scanner console = new Scanner(System.in);

    private Console() {}

    public static String nextLine() {
        return console.nextLine();
    }

    public static void pass() {
        Log.println("<Press Enter to Proceed>");
        nextLine();
    }

    public static String readName() {
        // TODO: Reject invalid names
        return console.nextLine().trim();
    }

    public static int readChoice() {
        try {
            return Integer.parseInt(console.nextLine().trim());
        } catch (Exception e) {
            return -1;
        }
    }
}
