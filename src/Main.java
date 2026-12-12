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
        String name;
        while ((name = Console.readName()) == null) {
            Log.red("Invalid name! A name must be 3-10 characters. " +
                    "It must starts with a letter, and contains only letters, digits, and underscores.");
        }
        this.name = name;
        announcement.addMessage(new Message(day, "Tim", "message", "Welcome", 
            "Welcome to Supermarket simulator, where you try to pay off your 50 000 dollar debt, and become rich."));
    }

    private void mainMenu() {
        while (true) {
            Log.clear();
            endgame();  // Check if the game ends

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

            if (supermarket.getBalance() < -80000 && onceActivate) {
                announcement.addMessage(new Message(day, "System", "Urgent", "Debt", 
                    "You are going to go bankrupt if you exceed debt of 100 000 dollars!"));

                onceActivate = !onceActivate;
                // Once activate is a 1 time message system that warns the user if they are going to reach -100 000 dollars.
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
                    Log.println("Day " + day + " has started.");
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
                    Log.println("Invalid choice");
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
            Log.green("Congratulations! You have won the game!");
            Log.println("You have achieved a rating of 5.0.");
            Log.println("Thank you for playing!");
            Console.pass();
            System.exit(0);
        }
        if (supermarket.getBalance() < -100000) { // Also make sure this is negative!
            Log.clear();
            Log.red("Game Over! You have lost the game!");
            Log.println("You have a negative balance of $" + String.format("%.2f", supermarket.getBalance()));
            Log.println("Thank you for playing!");
            Console.pass();
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        new Main();
    }
}

