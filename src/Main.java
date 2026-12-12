import tool.Console;
import tool.Log;

public class Main {
    private String name;
    private int day = 0;

    private Supermarket supermarket = new Supermarket();
    private Hiring hiring = new Hiring();
    private Announcement announcement = new Announcement();
    private Journal journal = new Journal(announcement);
    private Information information = new Information(journal);
    private Cheats cheating = new Cheats(supermarket);
    
    private boolean onceActivate = true;

    private void introduction() {
        Log.clear();
        
        Log.println(Log.LIGHT_RED, "You have a supermarket with $50,000 in debt.");
        Console.pass();
        Log.clear();

        Log.println(Log.LIGHT_YELLOW, "Your job is to make your business prosperous.");
        Console.pass();
        Log.clear();

        Log.println(Log.CYAN, "Customers will arrive to your store in 1 day.");
        Console.pass();
        Log.clear();
    }

    private void promptName() {
        Log.print(Log.CYAN, "Name of your Supermarket? ");
        String name;
        while ((name = Console.readName()) == null) {
            Log.red("Invalid name! A name must be 3-10 characters. " +
                    "It must start with a letter, and contains only letters, digits, and underscores.");
        }
        this.name = name;
        announcement.addMessage(new Message(day, "Tim", "message", "Welcome", 
            "Welcome to Supermarket simulator, where you try to pay off your 50 000 dollar debt, and become rich."));
    }

    private void mainMenu() {
        while (true) {
            Log.clear();
            endgame();  // Check if the game ends

            Log.println(Log.CYAN, "=== Welcome to " + name + "'s Supermarket! ===");
            Log.println();

            // Dynamic cash colour: Red when in debt, Light Green when positive
            double balance = supermarket.getBalance();
            String cashText = "Cash: $" + String.format("%.2f", balance);
            if (balance < 0) {
                Log.println(Log.LIGHT_RED, cashText);
            } else {
                Log.println(Log.LIGHT_GREEN, cashText);
            }

            Log.println(Log.LIGHT_BLUE, "Day: " + day);
            Log.println(Log.LIGHT_YELLOW, "Rating: " + String.format("%.1f", supermarket.getRating()) + " / 5.0");
            Log.println();

            int unread = announcement.countUnreadMessages();
            if (unread > 0) {
                Log.println(Log.LIGHT_YELLOW, "1. Announcements (" + unread + " NEW!)");
            } else {
                Log.println(Log.LIGHT_BLUE, "1. Announcements");
            }
            Log.println(Log.LIGHT_BLUE, "2. Information");
            Log.println(Log.LIGHT_BLUE, "3. Hiring");
            Log.println(Log.LIGHT_BLUE, "4. Supermarket");
            Log.println(Log.LIGHT_GREEN, "5. Next Day");
            Log.println(Log.LIGHT_GRAY, "0. Exit");
            Log.println();

            Log.print(Log.CYAN, "Enter your action: ");
            int choice = Console.readChoice();

            if (supermarket.getBalance() < -80000 && onceActivate) {
                announcement.addMessage(new Message(day, "System", "Urgent", "Debt", 
                    "You are going to go bankrupt if you exceed debt of 100 000 dollars!"));

                onceActivate = !onceActivate;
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
                    day++;
                    Log.println();
                    Log.println(Log.CYAN, "--- Day " + day + " has started ---");
                    simulateDay();
                    Console.pass();
                    break;
                case 6:
                    cheating.openMenu();
                    break;
                case 0:
                    System.exit(0);
                    break;
                default:
                    Log.println(Log.LIGHT_RED, "Invalid choice");
                    Console.pass();
                    break;
            }
            endgame();
        }
    }

    private void simulateDay() {
        int customerCount = 5;
        for (int i = 1; i <= customerCount; i++) {
            Customer c = new Customer(Customer.Type.GENERAL, "Customer #" + i, 100.0);
            c.enterSupermarket();                           // CUSTOMER ENTER SUPERMARKET
            c.pay(supermarket.getShelves(), supermarket); // CUSTOMER PAY
            supermarket.updateRating(c.getSatisfaction(announcement, day)); // CUSTOMER GIVE RATING
            c.exitSupermarket(supermarket); // CUSTOMER LEAVE SUPERMARKET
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
            Log.println(Log.RED, "You exceeded the debt limit with a balance of $" + String.format("%.2f", supermarket.getBalance()));
            Log.println(Log.LIGHT_GRAY, "Thank you for playing!");
            Console.pass();
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        new Main();
    }
}
