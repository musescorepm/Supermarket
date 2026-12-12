import tool.Console;
import tool.Log;

public class Main {
    private String name;

    private Supermarket supermarket = new Supermarket();
    private Hiring hiring = new Hiring();
    private Information information = new Information(supermarket.getJournal());
    private Cheats cheating = new Cheats(supermarket);
    private Announcement announcement = new Announcement();

    private boolean urgentMessageActivated = false;

    private void introduction() {
        Log.clear();

        Log.println(Log.LIGHT_YELLOW, "You have a supermarket with $50,000 in debt.");
        Console.pass();
        Log.clear();

        Log.println(Log.LIGHT_YELLOW, "Your job is to make your business prosperous.");
        Console.pass();
        Log.clear();

        Log.println(Log.LIGHT_YELLOW, "Customers will arrive to your store in 1 day.");
        Console.pass();
        Log.clear();

        Log.println(Log.LIGHT_YELLOW, "Buy stock and fill your shelves before opening.");
        Console.pass();
        Log.clear();
    }

    private void promptName() {
        Log.prompt("Name of your Supermarket? ");
        String name;
        while ((name = Console.readName()) == null) {
            Log.error("Invalid name! A name must be 3-10 characters. " +
                    "It must start with a letter, and contains only letters, digits, and underscores.");
        }
        this.name = name;
        announcement.addMessage(new Message(supermarket.getDay(), "Tim", "Message", "Welcome",
            "Welcome to Supermarket simulator, where you try to pay off your 50 000 dollar debt, and become rich."));
    }

    private void mainMenu() {
        while (true) {
            Log.clear();
            endgame();  // Check if the game ends

            Log.heading("Welcome to " + name + "'s Supermarket!");
            Log.println();

            // Dynamic cash color: Red when in debt, Light Green when positive
            double balance = supermarket.getBalance();
            String cashText = "Cash: $" + String.format("%.2f", balance);
            if (balance < 0) {
                Log.println(Log.LIGHT_RED, cashText);
            } else {
                Log.println(Log.LIGHT_GREEN, cashText);
            }

            int unread = announcement.countUnreadMessages();
            String badge = unread > 0 ? Log.color(Log.LIGHT_YELLOW, " (" + unread + " NEW!)") : "";
            Log.option(1, "Announcements" + badge);
            Log.option(2, "Information");
            Log.option(3, "Hiring");
            Log.option(4, "Supermarket");
            Log.option(5, "Open Supermarket");
            Log.option(0, "Exit");
            Log.println();

            Log.prompt("Enter your action: ");
            int choice = Console.readChoice();

            if (supermarket.getBalance() < -80000 && !urgentMessageActivated) {
                announcement.addMessage(new Message(supermarket.getDay(), "System", "Urgent", "Debt",
                    "You are going to go bankrupt if you exceed debt of 100 000 dollars!"));

                urgentMessageActivated = true;
            }

            switch (choice) {
                case 1:
                    announcement.openMenu();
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
                    new Opening(supermarket).run();
                    checkPriceHints();
                    Console.pass();
                    break;
                case 6:
                    cheating.openMenu();
                    break;
                case 0:
                    System.exit(0);
                    break;
                default:
                    Log.error("Invalid choice");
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

    private void endgame() {
        if (supermarket.getRating() >= 5.0) {
            Log.clear();
            Log.println(Log.LIGHT_GREEN, "=== CONGRATULATIONS! YOU HAVE WON THE GAME! ===");
            Log.println(Log.LIGHT_YELLOW, "You have achieved a rating of 5.0.");
            Log.println(Log.CYAN, "Thank you for playing!");
            Console.pass();
            System.exit(0);
        }
        if (supermarket.getBalance() < -100000) {
            Log.clear();
            Log.println(Log.LIGHT_RED, "=== GAME OVER! YOU HAVE LOST THE GAME! ===");
            Log.error("You exceeded the debt limit with a balance of $" + String.format("%.2f", supermarket.getBalance()));
            Log.println(Log.CYAN, "Thank you for playing!");
            Console.pass();
            System.exit(0);
        }
    }
    public void checkPriceHints() {
        for (Item.Type type : Item.Type.values()) {
            if (supermarket.getPriceSkips(type) >= 5) {
                announcement.addMessage(new Message(supermarket.getDay(),"Aiden","Hint","Too Expensive", "Customers keep on walking past " + type + ". Maybe consider lowering the price~~"));
            }
        }
    }

    public static void main(String[] args) {
        new Main();
    }
}
