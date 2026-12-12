import java.util.ArrayList;
import java.util.EnumMap;
import tool.Console;
import tool.Log;
import java.util.LinkedHashMap;
import tool.Text;

public class Supermarket {
    private static final int INIT_SHELVES = 3;
    public static final int SHELF_CAPACITY = 20;

    private double balance = -50_000;
    private double rating = 3.;
    private double cleanliness = 100;  // 0-100
    private int popularity = 0;
    private final ArrayList<Item> shelves = new ArrayList<>();
    private final EnumMap<Item.Type, Integer> stock = new EnumMap<>(Item.Type.class);
    private static final EnumMap<Item.Type, Double> sellPrice = new EnumMap<>(Item.Type.class);

    public Supermarket() {
        for (int i = 0; i < INIT_SHELVES; i++) newShelf();
        for (Item.Type type : Item.Type.values()) {
            sellPrice.put(type, type.getMarketPrice());
        }
    }

    public Supermarket(double rating, int cleanliness) {
        this();
        this.rating = rating;
        this.cleanliness = cleanliness;
    }

    public double getBalance() {
        return balance;
    }

    public double getRating() {
        return rating;
    }

    public double getCleanliness() {
        return cleanliness;
    }

    public int getPopularity() {
        return popularity;
    }

    public int countShelves() {
        return shelves.size();
    }

    public int getStock(Item.Type type) {
        return stock.getOrDefault(type, 0);
    }

    public Item getItem(int shelveIndex) {
        return shelves.get(shelveIndex).clone();
    }

    public void setSellPrice(Item.Type type, double price) {
        if (type == Item.Type.NONE || price <= 0) {
            throw new IllegalArgumentException();
        }
        sellPrice.put(type, price);
    }

    public static double getSellPrice(Item.Type type) {
        return sellPrice.get(type);
    }

    public boolean purchaseItems(Item item) {
        if (item.getType() == Item.Type.NONE || item.getAmount() <= 0 || !addStock(item)) {
            return false;
        }
        balance -= item.getType().getMarketPrice() * item.getAmount();
        return true;
    }

    public boolean addStock(Item item) {
        long total = (long) getStock(item.getType()) + item.getAmount();
        if (total < 0) return false;
        stock.put(item.getType(), (int) total);
        return true;
    }

    public void newShelf() { // ADDS A NEW SHELF TO THE SUPERMARKET
        shelves.add(new Item());
    }

    public boolean fillShelf(int shelfIndex, Item.Type type, int quantity) { // FILLS A SHELF WITH A SPECIFIC ITEM TYPE AND QUANTITY
        if (shelfIndex < 0 || shelfIndex >= shelves.size() || quantity <= 0
                || quantity > getStock(type)) return false;

        Item shelf = shelves.get(shelfIndex);
        if ((!shelf.isEmpty() && shelf.getType() != type)
                || quantity > SHELF_CAPACITY - shelf.getAmount()) return false;

        shelves.set(shelfIndex, new Item(type, shelf.getAmount() + quantity));
        stock.put(type, getStock(type) - quantity);
        return true;
    }

    public boolean emptyShelf(int shelfIndex) {
        Item shelf = shelves.get(shelfIndex);
        if (shelf.isEmpty() || !addStock(shelf)) return false;
        shelves.set(shelfIndex, new Item());
        return true;
    }

    // Return null if fail
    public Item takeFromShelf(int shelfIndex, int amount) {
        Item shelf = shelves.get(shelfIndex);
        if (shelf.isEmpty() || shelf.getAmount() < amount) return null;
        shelf.changeAmount(-amount);
        return new Item(shelf.getType(), amount);
    }

    // Return null if fail
    public Item takeAllFromShelf(int shelfIndex) {
        Item shelf = shelves.get(shelfIndex);
        return takeFromShelf(shelfIndex, shelf.getAmount());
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

    public ArrayList<Item> getShelves() {
        return shelves;
    }

    public void updateRating(double satisfy) {
        // Makes the customer able to make a rating
        double change = (satisfy - 80.0) / 400.0;
        rating = Math.max(0.0, Math.min(5.0, rating + change));
    }

    public void openMenu() {
        while (true) {
            Log.clear();

            Log.println(Log.CYAN, "=== Supermarket Management ===");
            Log.println(Log.LIGHT_BLUE, "1. View stock");
            Log.println(Log.LIGHT_BLUE, "2. Purchase items");
            Log.println(Log.LIGHT_BLUE, "3. Set sell price");
            Log.println(Log.LIGHT_BLUE, "4. View shelves");
            Log.println(Log.LIGHT_BLUE, "5. Fill shelf");
            Log.println(Log.LIGHT_BLUE, "6. Empty shelf into stock");
            Log.println(Log.LIGHT_YELLOW, "7. Buy Shelf ($10,000)");
            Log.println(Log.LIGHT_GRAY, "0. Back");
            Log.println();

            Log.print(Log.CYAN, "Enter your action: ");
            switch (Console.readChoice()) {
                case 1 -> {
                    boolean anyStock = false;
                    Log.println(Log.CYAN, "--- Backroom Stock ---");
                    for (Item.Type type : Item.Type.values()) {
                        if (type != Item.Type.NONE && getStock(type) > 0) {
                            Log.println(Log.LIGHT_GREEN, String.format("%s | Backroom: %d | Sell price: $%.2f",
                                    type, getStock(type), getSellPrice(type)));
                            anyStock = true;
                        }
                    }
                    if (!anyStock) {
                        Log.println(Log.LIGHT_RED, "You have no stock yet!");
                    }
                    Console.pass();
                }
                case 2 -> {
                    Item.Type type = chooseProduct();
                    if (type == null) {
                        Console.pass();
                        break;
                    }
                    Log.print(Log.LIGHT_YELLOW, String.format("Quantity to buy at $%.2f each: ", type.getMarketPrice()));
                    int quantity = Console.readChoice();
                    if (purchaseItems(new Item(type, quantity))) {
                        Log.println(Log.LIGHT_GREEN, "Added " + quantity + "x " + type + " to backroom stock.");
                    } else {
                        Log.println(Log.LIGHT_RED, "Invalid stock quantity.");
                    }
                    Console.pass();
                }
                case 3 -> {
                    Item.Type type = chooseProduct();
                    if (type == null) {
                        Console.pass();
                        break;
                    }
                    Log.print(Log.LIGHT_YELLOW, "New sell price: ");
                    try {
                        setSellPrice(type, Double.parseDouble(Console.nextLine()));
                        Log.println(Log.LIGHT_GREEN, "Price updated for " + type + ".");
                        Console.pass();
                    } catch (IllegalArgumentException e) {
                        Log.println(Log.LIGHT_RED, "Enter a valid price.");
                        Console.pass();
                    }
                }
                case 4 -> {
                    Log.println(Log.CYAN, "--- Store Shelves ---");
                    for (int i = 0; i < countShelves(); i++) {
                        Item item = getItem(i);
                        if (item.isEmpty()) {
                            Log.println(Log.LIGHT_RED, "Shelf " + (i + 1) + ": [EMPTY]");
                        } else if (item.getAmount() <= 5) {
                            Log.println(Log.LIGHT_YELLOW, "Shelf " + (i + 1) + ": " + item.getType() + " x " + item.getAmount() + " (Low Stock!)");
                        } else {
                            Log.println(Log.LIGHT_GREEN, "Shelf " + (i + 1) + ": " + item.getType() + " x " + item.getAmount());
                        }
                    }
                    Console.pass();
                }
                case 5 -> {
                    Item.Type type = chooseProduct();
                    if (type == null) {
                        Console.pass();
                        break;
                    }
                    Log.print(Log.LIGHT_YELLOW, "Shelf number: ");
                    int shelf = Console.readChoice() - 1;
                    Log.print(Log.LIGHT_YELLOW, "Quantity to move: ");
                    int quantity = Console.readChoice();
                    if (fillShelf(shelf, type, quantity)) {
                        Log.println(Log.LIGHT_GREEN, "Shelf filled.");
                    } else {
                        Log.println(Log.LIGHT_RED, "Invalid shelf number, product, stock, or capacity.");
                    }
                    Console.pass();
                }
                case 6 -> {
                    Log.print(Log.LIGHT_YELLOW, "Shelf number: ");
                    if (emptyShelf(Console.readChoice() - 1)) {
                        Log.println(Log.LIGHT_GREEN, "Moved shelf items into stock.");
                    } else {
                        Log.println(Log.LIGHT_RED, "Could not empty that shelf.");
                    }
                    Console.pass();
                }
                case 7 -> {
                    Log.println(Log.YELLOW, "Cost: $10,000");
                    Log.print(Log.LIGHT_YELLOW, "Are you sure you want to buy a shelf? (y/n): ");
                    if (Console.nextLine().equalsIgnoreCase("y")) {
                        balance -= 10_000;
                        newShelf();
                        Log.println(Log.LIGHT_GREEN, "Added a shelf.");
                        Log.println(Log.CYAN, "You have " + countShelves() + " shelves now.");
                    } else {
                        Log.println(Log.LIGHT_GRAY, "Cancelled.");
                    }
                    Console.pass();
                }
                case 0 -> {
                    return;
                }
                default -> {
                    Log.println(Log.LIGHT_RED, "Invalid choice");
                    Console.pass();
                }
            }
        }
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }
}

class Journal {
    private static ArrayList<Transaction> journal = new ArrayList<>();
    private static Announcement announcements;

    public Journal(Announcement announcements) {
        Journal.announcements = announcements;
    }

    public Journal() {}

    public static void addEntry(Transaction t) {
        journal.add(t);
    }

    public static void printJournal() {
        System.out.println("| Date |          Accounts          |   Debits  |  Credits  |");
        System.out.println("|      |                            |           |           |");
        for (Transaction t: journal) {
            if (t != null) {
                System.out.println(t.printEntry());
                System.out.println("|      |                            |           |           |");
            }
        }
    }

    public static void printBalanceSheet() {
        String[] veg = {"cucumber", "carrot", "tomato", "potato", "white cabbage", "pumpkin", "wheat", "beet root", "beetroot", "sugar cane", "apple", "watermelon", "orange", "strawberry", "blueberry"};
        String debit, credit;
        double mi=0, cash=0, ar=0, building=0, land=0, equipment=0, supplies=0, loan=0, mortgage=0, ap=0, value;
        // Assets: Merchandise Inventory, Cash, Accounts Receivable, Building, Land, Equipment, Supplies
        // Liabilities: Bank Loan, Mortgage, Accounts Payable
        for (Transaction t: journal) {
            if (t != null) {
                debit = t.getDebit().toLowerCase();
                value = t.getValue();
                for (String s: veg) {
                    if (s.equals(debit)) {
                        mi += value;
                    }
                }
                switch (debit) {
                    case "cash" -> cash += value;
                    case "accounts receivable" -> ar += value;
                    case "building" -> building += value;
                    case "land" -> land += value;
                    case "equipment" -> equipment += value;
                    case "supplies" -> supplies += value;

                    case "bank loan" -> loan -= value;
                    case "mortgage" -> ar -= value;
                    case "accounts payable" -> building -= value;
                    default -> {}
                }

                credit = t.getCredit().toLowerCase();
                switch (credit) {
                    case "bank loan" -> loan += value;
                    case "mortgage" -> ar += value;
                    case "accounts payable" -> building += value;

                    case "cash" -> cash -= value;
                    case "accounts receivable" -> ar -= value;
                    case "building" -> building -= value;
                    case "land" -> land -= value;
                    case "equipment" -> equipment -= value;
                    case "supplies" -> supplies -= value;
                    default -> {}
                }
            }
        }

        System.out.println("                Balance Sheet");

        System.out.println("ASSETS");

        double sumCredits=0, sumDebits=0;
        double[] debits = {cash, ar, mi, supplies, building, land, equipment};
        String[] nameDebits = {"Cash", "Accounts Receivable", "Merchandise Inventory", "Supplies", "Building", "Land", "Equipment"};
        double[] credits = {ap, loan, mortgage};
        String[] nameCredits = {"Accounts Payable", "Bank Loan", "Mortgage"};

        for (int i = 0; i < 7; i++) {
            sumDebits += debits[i];
            if (debits[i]!=0) {
                System.out.println(Text.padSpaces(nameDebits[i], 24, true) + "   " + Text.padSpaces(String.valueOf(debits[i]),9, false));
            }
        }

        System.out.println("                           _________ ");
        System.out.println("Total Assets                         "+Text.padSpaces(String.valueOf(sumDebits), 9, false));
        System.out.println("LIABILITIES");

        for (int i = 0; i < 3; i++) {
            sumCredits += credits[i];
            if (credits[i]!=0) {
                System.out.println(Text.padSpaces(nameCredits[i], 24, true) + "   " + Text.padSpaces(String.valueOf(credits[i]),9, false));
            }
        }

        System.out.println("                           _________ ");
        System.out.println("Total Liabilities                    "+Text.padSpaces(String.valueOf(sumCredits), 9, false));
        System.out.println("OWNER'S EQUITY");
        System.out.println("Your Name, Capital                   "+Text.padSpaces(String.valueOf(sumDebits-sumCredits), 9, false));
        System.out.println("                                     _________");
        System.out.println("Total Liabilities & Owner's Equity   "+Text.padSpaces(String.valueOf(sumDebits), 9, false));
    }

    public static void printIncomeStatement() {
        // Income + COGS
        // Expense
        String debit,credit;
        double value;

        LinkedHashMap<String, Double> incomes = new LinkedHashMap<>();
        LinkedHashMap<String, Double> expenses = new LinkedHashMap<>();

        for (Transaction t: journal) {
            if (t != null) {
                debit = t.getDebit().toLowerCase();
                credit = t.getCredit().toLowerCase();
                value = t.getValue();

                if (debit.equals("c.o.g.s.") || debit.equals("cogs") || debit.equals("cost of goods sold") || debit.equals("c.o.g.s")) {
                    if (expenses.containsKey("cost of goods sold")) {
                        expenses.put("cost of goods sold", expenses.get("cost of goods sold")+value);
                    } else {
                        expenses.put("cost of goods sold", value);
                    }
                } else {
                    if (debit.contains("expense")) {
                        if (expenses.containsKey(debit)) {
                            expenses.put(debit, expenses.get(debit)+value);
                        } else {
                            expenses.put(debit, value);
                        }
                    }
                }


                if (credit.equals("fees earned")) {
                    if (incomes.containsKey(credit)) {
                        incomes.put("sales income", incomes.get("sales income")+value);
                    } else {
                        incomes.put("sales income", value);
                    }
                } else {
                    if (credit.contains("income") || credit.contains("earned")) {
                        if (incomes.containsKey(credit)) {
                            incomes.put(credit, incomes.get(credit)+value);
                        } else {
                            incomes.put(credit, value);
                        }
                    }
                }
            }
        }

        double totalRev=0, totalExp=0;

        System.out.println("                Income Statement");

        System.out.println("REVENUE");
        for (String s: incomes.keySet()) {
            totalRev += incomes.get(s);
            System.out.println(Text.padSpaces(Text.capitalize(s), 24, true) + "   " + Text.padSpaces(String.valueOf(incomes.get(s)),9, false));
        }
        System.out.println("                           _________ ");
        System.out.println("Total Revenues                       "+Text.padSpaces(String.valueOf(totalRev), 9, false));

        System.out.println("\nEXPENSE");
        for (String s: expenses.keySet()) {
            totalExp += expenses.get(s);
            System.out.println(Text.padSpaces(Text.capitalize(s), 24, true) + "   " + Text.padSpaces(String.valueOf(expenses.get(s)),9, false));
        }
        System.out.println("                           _________ ");
        System.out.println("Total Expenses                       "+Text.padSpaces(String.valueOf(totalExp), 9, false));
        System.out.println("                                     _________");

        if (totalRev >= totalExp) {
            System.out.print("Net Income                           ");
        } else {
            System.out.print("Net Loss                             ");
        }
        System.out.println(Text.padSpaces(String.valueOf(totalRev-totalExp), 9, false));

        if (totalRev - totalExp < 0 && announcements != null) {
            announcements.addMessage(new Message(1, "System", "Debt", "Financial Position",
                "Your net worth is currently negative, meaning that your revenue is smaller than your expenses!"));
        }
    }
}

