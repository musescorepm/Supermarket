import java.util.ArrayList;
import tool.Console;
import tool.Log;

public class Main {
    private String name;
    private int day = 0;

    private ArrayList<String> messages = new ArrayList<>();
    private Supermarket supermarket = new Supermarket(messages);
    private Journal journal = new Journal();
    private Cheats cheating = new Cheats(new Supermarket(messages));

    private final Hiring hiring = new Hiring();
    private final Information information = new Information();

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

    private void mainMenu() {
        while (true) {
            Log.clear();

            Log.println("Welcome to " + name + "'s supermarket!");
            Log.println();

            Log.green("Cash: $" + String.format("%.2f", supermarket.getBalance()));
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
                case 6:
                    cheatMenu();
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

    private void cheatMenu() {
        Log.clear();
        Log.println("Cheat Menu:");
        Log.println("1. Cheat Shelves");
        Log.println("2. Cheat Stock");
        Log.println("3. Cheat Money");
        Log.println("4. Add Shelf");
        Log.println("0. Back");
        Log.println();

        Log.print("Enter your action: ");
        int choice = Console.readChoice();

        switch (choice) {
            case 1:
                cheating.cheatShelves();
                Log.println("The shelves have been filled.");
                Console.pass();
                break;
            case 2:
                cheating.cheatStock();
                Log.println("Stock has been filled.");
                Console.pass();
                break;
            case 3:
                cheating.cheatMoney();
                Log.println("$1000 has been added to your balance.");
                Console.pass();
                break;
            case 4:
                cheating.addShelf();
                Log.println("A new shelf has been added.");
                Console.pass();
                break;

            case 0:
                return;
            default:
                Log.println("Invalid choice");
                Console.pass();
                break;
        }
    }
    private Main() {
        introduction();
        promptName();
        mainMenu();
        endgame();
    }

    private void endgame() {
        if (supermarket.getRating() > 5.0) {
            Log.clear();
            Log.green("Congratulations! You have won the game!");
            Log.println("You have achieved a rating of 5.0.");
            Log.println("Thank you for playing!");
            Console.pass();
            System.exit(0);
        }
        if (supermarket.getBalance() < 100000) {
            Log.clear();
            Log.red("Game Over! You have lost the game!");
            Log.println("You have a negative balance of $" + String.format("%.2f", supermarket.getBalance()));
            Log.println("Thank you for playing!");
            Console.pass();
            System.exit(0);
        }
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

