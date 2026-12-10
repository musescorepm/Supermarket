import java.util.ArrayList;
import tool.Console;
import tool.Log;

public class Main {
    private String name;
    private int day = 0;

    private Journal journal = new Journal(1024);
    private Supermarket supermarket = new Supermarket();
    private final Hiring hiring = new Hiring();
    private final Information information = new Information(journal);
    private ArrayList<String> messages = new ArrayList<>();

    private void introduction() {
        Log.println("You have a supermarket with 50'000 in debt");
        Console.pass();
        Log.clear();

        Log.println("Your job is to make your business prosperous");
        Console.pass();
        Log.clear();

        Log.println("Customers will arrive to your store in 1 day.");
        Console.pass();
        Log.clear();
    }

    private void promptName() {
        Log.println("Name of your Supermarket?");
        name = Console.readName();
    }

    private void startDayTimer() {
        Thread dayThread = new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    try {
                        // 6-minute timer in the background
                        Thread.sleep(360000);
                        day++;
                        messages.add("Day " + day + " has passed!");
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }
        });
        dayThread.setDaemon(true);
        dayThread.start();
    }

    private void mainMenu() {
        while (true) {
            Log.clear();

            Log.println("Welcome to " + name + "'s supermarket!");
            Log.println();

            Log.green("Cash: $" + String.format("%.2f", supermarket.getBalance()));
            Log.green("Debt: $" + String.format("%.2f", supermarket.getDebt()));
            Log.println("Day: " + day);
            Log.yellow("Rating: " + String.format("%.1f", supermarket.getRating()));
            Log.println();

            Log.println("1. Announcements");
            Log.println("2. Information");
            Log.println("3. Hiring");
            Log.println("4. Supermarket");
            Log.println("5. Next Day");
            Log.println("0. Exit");
            Log.println();

            Log.print("Enter your action: ");
            int choice = Console.readChoice();

            switch (choice) {
                case 1:
                    announcements();
                    break;
                case 2:
                    information.openMenu();
                    break;
                case 3:
                    hiring.openMenu();
                    break;
                case 4:
                    supermarket.openMenu();
                    break;
                case 5:
                    day++;
                    Log.println("Day " + day + " has started.");
                    break;
                case 0:
                    System.exit(0);
                    break;
                default:
                    Log.println("Invalid choice");
                    Console.pass();
                    break;
            }
        }
    }

    private Main() {
        introduction();
        promptName();
        startDayTimer(); // Starts the 6-minute clock once in the background
        mainMenu();
    }

    private void announcements() {
        Log.println(Log.LIGHT_YELLOW, "List of Messages:");

        if (messages.isEmpty()) {
            Log.println(Log.LIGHT_RED, "-- No Messages --");
        } else {
            for (String message : messages) {
                Log.println(Log.LIGHT_GREEN, message);
            }
        }
        Log.println(Log.LIGHT_YELLOW, "\n Back?");
        Console.pass();
    }

    public static void main(String[] args) {
        new Main();
    }
}

