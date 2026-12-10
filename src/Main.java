import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import tool.Console;
import tool.Log;

public class Main {
    private static int INIT_MONEY = -50000;

    private String name;
    private double money = INIT_MONEY;
    private int day = 0;

    private Supermarket2 supermarket = new Supermarket2();
    private Journal journal = new Journal(1024);
    private final Hiring hiring = new Hiring();
    private final Information information = new Information(journal);
    private ArrayList<String> messages = new ArrayList<>();
    private List<Customer> customers = Collections.synchronizedList(new ArrayList<>());

    private void introduction() {
        Log.println(Log.LIGHT_RED, "You have a supermarket with 50'000 in debt");
        Console.pass();
        Log.clear();

        Log.println(Log.LIGHT_GREEN, "Your job is to make your business prosperous");
        Console.pass();
        Log.clear();

        Log.println(Log.CYAN, "Customers will arrive to your store in 1 day.");
        Console.pass();
        Log.clear();
    }

    private void promptName() {
        Log.println(Log.LIGHT_YELLOW, "Name of your Supermarket?");
        name = Console.readName();
    }

    private void customerCome() {
        Thread customerThread = new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    try {
                        Thread.sleep(10000);
                        if (day >= 1) {
                            Customer customer = new Customer(Customer.Type.GENERAL, "Customer", 100);
                            customers.add(customer);
                        }
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }
        });
        customerThread.setDaemon(true);
        customerThread.start();
    }

    private void mainMenu() {
        while (true) {
            Log.clear();

            Log.println(Log.CYAN, "=== Welcome to " + name + "'s supermarket! ===");
            Log.println();

            // Colors money red if in debt, green if positive
            String moneyColor = (money < 0) ? Log.LIGHT_RED : Log.LIGHT_GREEN;
            Log.println(moneyColor, "Money: $" + String.format("%.2f", money));
            Log.println(Log.LIGHT_BLUE, "Day: " + day);
            Log.println(Log.LIGHT_YELLOW, "Rating: " + String.format("%.1f", supermarket.getRating()));
            Log.println();

            Log.println(Log.LIGHT_PURPLE, "1. Announcements");
            Log.println(Log.CYAN, "2. Information");
            Log.println(Log.BLUE, "3. Hiring");
            Log.println(Log.GREEN, "4. Supermarket");
            Log.println(Log.YELLOW, "5. Next Day");
            Log.println(Log.RED, "0. Exit");
            Log.println();

            Log.print(Log.LIGHT_YELLOW + "Enter your action: " + Log.RESET);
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
                case 5:
                    day++;
                    Log.println(Log.LIGHT_BLUE, "Day " + day + " has started.");
                    Console.pass();
                    break;
                case 0:
                    Log.println(Log.LIGHT_GRAY, "Closing supermarket...");
                    System.exit(0);
                    break;
                default:
                    Log.println(Log.RED, "Invalid choice");
                    Console.pass();
                    break;
            }
        }
    }

    private Main() {
        introduction();
        promptName();
        customerCome();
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
        Log.println(Log.LIGHT_YELLOW, "\nBack?");
        Console.pass();
    }

    private void Supermarketthing() {
        Log.clear();
        Log.println(Log.CYAN, "=== Welcome to the Supermarket! ===");
        Log.println(Log.LIGHT_BLUE, "1. View Stock");
        Log.println(Log.LIGHT_GREEN, "2. Purchase Items");
        Log.println(Log.LIGHT_YELLOW, "3. Set Price");
        Log.println(Log.LIGHT_PURPLE, "4. View Inventory");
        Log.println(Log.LIGHT_GRAY, "5. Back");
        Log.print(Log.LIGHT_YELLOW + "Enter your action: " + Log.RESET);
        int choice1 = Console.readChoice();

        switch (choice1) {
            case 1:
                Log.println(Log.LIGHT_BLUE, "Viewing Stock...");
                // ADD AIDEN CODE
                break;
            case 2:
                Log.println(Log.LIGHT_GREEN, "Purchasing Items...");
                Log.println(Log.LIGHT_YELLOW, "\nEnter the item name:\n");

                Log.println(Log.GREEN, " Cucumber: 0");
                Log.println(Log.YELLOW, " Carrot: 1");
                Log.println(Log.RED, " Tomato: 2");
                Log.println(Log.LIGHT_YELLOW, " Potato: 3");
                Log.println(Log.LIGHT_GREEN, " Cabbage: 4");
                Log.println(Log.YELLOW, " Pumpkin: 5");
                Log.println(Log.LIGHT_YELLOW, " Wheat: 6");
                Log.println(Log.PURPLE, " Beetroot: 7");
                Log.println(Log.LIGHT_GREEN, " Sugarcane: 8");
                Log.println(Log.LIGHT_RED, " Apple: 9");
                Log.println(Log.GREEN, " Watermelon: 10");
                Log.println(Log.YELLOW, " Orange: 11");
                Log.println(Log.LIGHT_RED, " Strawberry: 12");
                Log.println(Log.LIGHT_BLUE, " Blueberry: 13\n");

                Log.println(Log.LIGHT_YELLOW, "What do you want to buy? (Enter the number): ");
                int itemChoice = Console.readChoice();

                Log.println(Log.LIGHT_YELLOW, "How many do you want to buy? ");
                int quantity = Console.readChoice();

                supermarket.purchaseItems(itemChoice, quantity);
                Console.pass();
                break;
            case 3:
                Log.println(Log.LIGHT_YELLOW, "Setting Price...");
                // AIDEN CODE
                break;
            case 4:
                Log.println(Log.LIGHT_PURPLE, "Viewing Inventory...");
                break;
            case 5:
                Log.println(Log.LIGHT_GRAY, "Going Back...");
                break;
            default:
                Log.println(Log.RED, "Invalid choice");
                Console.pass();
                break;
        }
    }

    public static void main(String[] args) {
        new Main();
    }
}
