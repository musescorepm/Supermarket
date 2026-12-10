import java.util.ArrayList;
import tool.Console;
import tool.Log;
import java.util.Random;
import java.util.Scanner;

public class Main {
    private static int INIT_MONEY = -50000;

    private String name;
    private double money = INIT_MONEY;
    private int day = 0;
    private int customers = 0;

    private Supermarket supermarket = new Supermarket();
    private final Hiring hiring = new Hiring();
    private Journal journal = new Journal(1024);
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

    private void customerDelay() {
        Thread dayThread = new Thread(new Runnable() {
            @Override
            public void run() {
                Random rand = new Random();

                int randomDelay = rand.nextInt(10000) + 5000; // Random delay between 5 and 15 seconds
                while (true) {
                    try {
                        // 6-minute timer in the background
                        Thread.sleep(randomDelay);
                        customers++;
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

            Log.green("Money: $" + String.format("%.2f", money));
            Log.println("Day: " + day);
            Log.yellow("Rating: " + String.format("%.1f", supermarket.getRating()));
            Log.println();

            Log.println("1. Announcements");
            Log.println("2. Information");
            Log.println("3. Hiring");
            Log.println("4. Supermarket");
            Log.println("5. Exit");
            Log.println("6. Next Day");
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
                    Supermarketthing();
                    break;
                case 0:
                    System.exit(0);
                    break;
                case 6:
                    day++;
                    Log.println("Day " + day + " has started.");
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

    private void Supermarketthing() {
        Log.println("Welcome to the Supermarket!");
        Log.println("1. View Stock");
        Log.println("2. Purchase Items");
        Log.println("3. Set Price");
        Log.println("4. View Inventory");
        Log.println("5. Back");
        Log.print("Enter your action: ");
        int choice1 = Console.readChoice();

        Scanner scanner = new Scanner(System.in);

        switch (choice1) {
            case 1:
                Log.println("Viewing Stock...");
                // ADD AIDEN CODE
            case 2:
                Log.println("Purchasing Items...");
                Log.println("\n Enter the item name: ");
                Log.println("\n Cucumber: 0\n" + 
                            " Carrot: 1\n" + 
                            " Tomato: 2\n" + 
                            " Potato: 3\n" + 
                            " Cabbage: 4\n" + 
                            " Pumpkin: 5\n" + 
                            " Wheat: 6\n" + 
                            " Beetroot: 7\n" + 
                            " Sugarcane: 8\n" + 
                            " Apple: 9\n" + 
                            " Watermelon: 10\n" + 
                            " Orange: 11\n" + 
                            " Strawberry: 12\n" + 
                            " Blueberry: 13\n");

                Log.println("What do you want to buy? (Enter the number): ");
                int itemChoice = Console.readChoice();

                Log.println("How many do you want to buy? ");
                int quantity = Console.readChoice();

                supermarket.purchaseItems(itemChoice, quantity);
                break;
            case 3:
                Log.println("Setting Price...");
                // AIDEN CODE
                break;
            case 4:
                Log.println("Viewing Inventory...");
                // GEORGE CODE
            case 5:
                Log.println("Going Back...");
                break;
            default:
                Log.println("Invalid choice");
                Console.pass();
                break;
        }
    }

    public static void main(String[] args) {
        new Main();
    }
}
