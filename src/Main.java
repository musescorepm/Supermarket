import java.util.ArrayList;
import tool.Console;
import tool.Log;

public class Main {
    private static int INIT_MONEY = -50000;

    private String name;
    private double money = INIT_MONEY;
    private int day = 0;

    private Journal journal = new Journal(1024);
    private Supermarket supermarket = new Supermarket2(50, 50, 50, 50, journal);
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

            Log.green("Money: $" + String.format("%.2f", supermarket.getBalance()));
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
                    supermarketMenu();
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

    private Item.Type chooseProduct() {
        Item.Type[] types = Item.Type.values();
        for (int i = 1; i < types.length; i++) {
            Log.println((i - 1) + ". " + types[i]);
        }
        Log.print("Product number: ");
        int choice = Console.readChoice();
        if (choice < 0 || choice >= types.length - 1) {
            Log.println("Invalid product");
            return null;
        }
        return types[choice + 1];
    }

    private void supermarketMenu() {
        while (true) {
            Log.println("1. View stock");
            Log.println("2. Purchase items");
            Log.println("3. Set sell price");
            Log.println("4. View shelves");
            Log.println("5. Back");
            Log.println("6. Fill shelf");
            Log.println("7. Empty shelf into stock");
            Log.print("Enter your action: ");
            switch (Console.readChoice()) {
                case 1 -> {
                    for (Item.Type type : Item.Type.values()) {
                        if (type != Item.Type.NONE) {
                            Log.println(String.format("%s | Backroom: %d | Sell price: $%.2f",
                                    type, supermarket.getStock(type), supermarket.getSellPrice(type)));
                        }
                    }
                }
                case 2 -> {
                    Item.Type type = chooseProduct();
                    if (type == null) continue;
                    Log.print(String.format("Quantity to buy at $%.2f each: ", type.getMarketPrice()));
                    int quantity = Console.readChoice();
                    if (supermarket.purchaseItems(new Item(type, quantity))) {
                        Log.println("Added to backroom stock.");
                    } else {
                        Log.println("Invalid stock quantity.");
                    }
                }
                case 3 -> {
                    Item.Type type = chooseProduct();
                    if (type == null) continue;
                    Log.print("New sell price: ");
                    try {
                        supermarket.setSellPrice(type, Double.parseDouble(Console.nextLine()));
                        Log.println("Price updated.");
                    } catch (IllegalArgumentException e) {
                        Log.println("Enter a positive, finite price.");
                    }
                }
                case 4 -> {
                    for (int i = 0; i < supermarket.countShelves(); i++) {
                        Item item = supermarket.getItem(i);
                        Log.println("Shelf " + (i + 1) + ": " + item.getType() + " x " + item.getAmount());
                    }
                }
                case 5 -> { return; }
                case 6 -> {
                    Item.Type type = chooseProduct();
                    if (type == null) continue;
                    Log.print("Shelf number: ");
                    int shelf = Console.readChoice() - 1;
                    Log.print("Quantity to move: ");
                    int quantity = Console.readChoice();
                    Log.println(supermarket.fillShelf(shelf, type, quantity)
                            ? "Shelf filled." : "Check shelf number, product, stock and capacity.");
                }
                case 7 -> {
                    Log.print("Shelf number: ");
                    Log.println(supermarket.emptyShelf(Console.readChoice() - 1)
                            ? "Moved shelf items into stock." : "Could not empty that shelf.");
                }
                case 8 -> {
                    supermarket.buyShelf();
                    Log.println("Added a shelf.");
                }
                default -> Log.println("Invalid choice");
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

