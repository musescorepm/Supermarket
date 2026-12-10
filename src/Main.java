import java.util.ArrayList;
import java.util.Scanner;
import tool.Log;


public class Main {
    private static int INIT_MONEY = -50000;

    private String name;
    private double money = INIT_MONEY;
    private double rating = 3;
    private int day = 0;
    public ArrayList<String> messages = new ArrayList<>();

    private Scanner console = new Scanner(System.in);

    private void introduction() {
        Log.println("You have a supermarket with 50'000 in debt");
        Log.println("<Press Enter to Proceed>");
        console.nextLine();
        Log.clear();

        Log.println("Your job is to make your business prosperous");
        Log.println("<Press Enter to Proceed>");
        console.nextLine();
        Log.clear();

        Log.println("Customers will arrive to your store in 1 day.");
        Log.println("<Press Enter to Proceed>");
        console.nextLine();
        Log.clear();
    }

    private void promptName() {
        Log.println("Name of your Supermarket?");
        name = console.nextLine();
        // TODO: Reject invalid names
    }

    private void loop() {
        while (true) {
            Log.println("Welcome to " + name + "!");
            Log.println();

            Log.green("Money: " + String.format("%.2f", money) + "$");
            Log.yellow("Rating: " + String.format("%.1f", rating));
            Log.println();

            Log.println("1. Announcements");
            Log.println("2. Information");
            Log.println("3. Hiring");
            Log.println("4. Supermarket");
            Log.println("5. Exit");
            Log.println();

            Log.print("Enter your action: ");
            int choice = console.nextInt();

            switch (choice) {
                case 1 -> announcements();
                case 2 -> announcements();
                case 3 -> announcements();
                case 4 -> announcements();
                case 5 -> System.exit(0);
                default -> Log.println("Invalid choice");
            }

            Log.println("<Press Enter to Proceed>");
            console.nextLine();
            Log.clear();
        }
    }

    private Main() {
        introduction();
        promptName();
        loop();
    }

    private double taxes(double a) {
        if (money < 0) {
            return (a * -1) - (a * -1) * 0.1;
        }
        return a - a * 0.1;
    }

    private void announcements() {
        Log.println(Log.LIGHT_YELLOW, "List of Messages:");

        if (messages.isEmpty()) {
            Log.println(Log.LIGHT_RED, "-- No Messages --");
        }else {
            for (String message : messages) {
                Log.println(Log.LIGHT_GREEN, message);
            }
        }
    }

    private void nextDay() {
        day++;
    }

    static void main(String[] args) {
        new Main();
    }
}
