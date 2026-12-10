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
    // Make a list of customers that will come to the supermarket.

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
                    Supermarketthing();
                    break;
                case 5:
                    day++;
                    Log.println("Day " + day + " has started.");
                    Console.pass();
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
                Console.pass();
                break;
            case 3:
                Log.println("Setting Price...");
                // AIDEN CODE
                break;
            case 4:
                Log.println("Viewing Inventory...");
                break;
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

