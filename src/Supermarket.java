import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import tool.Console;
import tool.Log;

public class Supermarket {
    private static final int INIT_SHELVES = 3;
    public static final int MAX_SHELVES = 24;
    public static final int SHELF_CAPACITY = 20;
    private static final double WEEKLY_TAX_RATE = 0.10;
    private final Hiring hiring = new Hiring();

    private final Announcement announcements = new Announcement();
    private int purchasedShelves;
    private double weeklyProfit;
    private String name = "";
    private int day = 1;
    private double balance = -50_000.0;
    private double rating = 3.;
    private int popularity = 0;
    private final ArrayList<Item> shelves = new ArrayList<>();
    private final Journal journal = new Journal();
    private final EnumMap<Item.Type, Integer> stock = new EnumMap<>(Item.Type.class);
    private final EnumMap<Item.Type, Double> sellPrice = new EnumMap<>(Item.Type.class);
    private final EnumMap<Item.Type, Integer> priceSkips = new EnumMap<>(Item.Type.class);

    private Runnable statusChanged = () -> {};
    private Runnable shelvesChanged = () -> {};

    public Supermarket() {
        journal.addEntry(new Transaction("Opening debt", "Cash", -balance, getDay()));
        for (int i = 0; i < INIT_SHELVES; i++) shelves.add(new Item());
        for (Item.Type type : Item.Type.values()) {
            sellPrice.put(type, type.getMarketPrice());
        }
    }

    public Supermarket(double rating) {
        this();
        this.rating = rating;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        statusChanged.run();
    }

    void onStatusChanged(Runnable listener) {
        statusChanged = listener;
    }

    void onShelvesChanged(Runnable listener) {
        shelvesChanged = listener;
    }

    public double getBalance() {
        return balance;
    }

    public Journal getJournal() {
        return journal;
    }

    public int getDay() {
        return day;
    }

    public void addCash(double dollars) {
        balance += dollars;
        journal.addEntry(new Transaction("Cash", "Capital", dollars, day));
        statusChanged.run();
    }

    public Announcement getAnnouncements() {
        return announcements;
    }

    public void nextDay() {
        for (var entry : priceSkips.entrySet()) {
            // To Aiden: I suggest using a skip percentage instead of an absolute amount
            if (entry.getValue() >= 5) {
                announcements.addMessage(new Message(day, "Aiden", "Hint", "Price check: " + entry.getKey(),
                        "%d shoppers passed on %s at $%.2f today. Try a lower price.".formatted(
                                entry.getValue(), entry.getKey(), getSellPrice(entry.getKey()))));
            }
        }
        priceSkips.clear();
        if (day % 7 == 0)
            collectWeeklyTax();
        employeesWork();
        day++;
        statusChanged.run();
        increaseRating();
    }

    private void collectWeeklyTax() {
        double tax = Math.max(0, weeklyProfit) * WEEKLY_TAX_RATE;
        if (tax > 0) {
            balance -= tax;
            journal.addEntry(new Transaction("Income Tax Expense", "Cash", tax, day));
        }
        String notice = "Days %d-%d: sales less cost of goods sold came to $%.2f. ".formatted(
                day - 6, day, weeklyProfit)
                + "Tax on profit: %.0f%%. Amount collected: $%.2f.".formatted(WEEKLY_TAX_RATE * 100, tax);
        announcements.addMessage(new Message(day, "IRS", "Tax", "Week " + day / 7 + " tax statement", notice));
        weeklyProfit = 0;
    }

    public void checkout(double sales, double cost) {
        balance += sales;
        weeklyProfit += sales - cost;
        journal.addEntry(new Transaction("Cash", "Sales Income", sales, day));
        journal.addEntry(new Transaction("Cost of Goods Sold", "Merchandise Inventory", cost, day));
        statusChanged.run();
    }

    public double getRating() {
        return rating;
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
        if (!Double.isFinite(price) || price < 0.01) {
            throw new IllegalArgumentException();
        }
        sellPrice.put(type, price);
    }

    public double getSellPrice(Item.Type type) {
        return sellPrice.get(type);
    }

    public int getShelfStock(Item.Type type) {
        int total = 0;
        for (Item shelf : shelves) {
            if (type == shelf.getType()) {
                total += shelf.getAmount();
            }
        }
        return total;
    }

    public boolean purchaseItems(Item item) {
        if (!addStock(item)) {
            return false;
        }
        double cost = item.getType().getMarketPrice() * item.getAmount();
        balance -= cost;
        journal.addEntry(new Transaction("Merchandise Inventory", "Cash", cost, day));
        statusChanged.run();
        return true;
    }

    public boolean addStock(Item item) {
        if (item.isEmpty()) return false;
        long total = (long) getStock(item.getType()) + item.getAmount();
        stock.put(item.getType(), (int) total);
        return true;
    }

    public double nextShelfPrice() {
        return 5_000 + 2_000.0 * purchasedShelves;
    }

    public boolean buyShelf() {
        if (!newShelf()) return false;
        double price = nextShelfPrice();
        balance -= price;
        journal.addEntry(new Transaction("Equipment", "Cash", price, day));
        purchasedShelves++;
        statusChanged.run();
        return true;
    }

    public boolean newShelf() {
        if (countShelves() >= MAX_SHELVES) return false;
        shelves.add(new Item(Item.Type.CUCUMBER));  // Default shelf type
        shelvesChanged.run();
        return true;
    }

    public boolean fillShelf(int shelfIndex, Item.Type type, int quantity) { // FILLS A SHELF WITH A SPECIFIC ITEM TYPE AND QUANTITY
        if (shelfIndex < 0 || shelfIndex >= shelves.size() || quantity <= 0
                || quantity > getStock(type)) return false;

        Item shelf = shelves.get(shelfIndex);
        if ((!shelf.isEmpty() && shelf.getType() != type)
                || quantity > SHELF_CAPACITY - shelf.getAmount()) return false;

        shelves.set(shelfIndex, new Item(type, shelf.getAmount() + quantity));
        stock.put(type, getStock(type) - quantity);
        shelvesChanged.run();
        return true;
    }

    public boolean emptyShelf(int shelfIndex) {
        if (shelfIndex < 0 || shelfIndex >= shelves.size()) return false;
        Item shelf = shelves.get(shelfIndex);
        if (shelf.isEmpty() || !addStock(shelf)) return false;
        shelves.set(shelfIndex, new Item());
        shelvesChanged.run();
        return true;
    }

    // Return null if fail
    public Item takeFromShelf(int shelfIndex, int amount) {
        Item shelf = shelves.get(shelfIndex);
        if (amount <= 0 || shelf.getAmount() < amount) return null;
        shelf.changeAmount(-amount);
        shelvesChanged.run();
        return new Item(shelf.getType(), amount);
    }

    // Return null if fail
    public Item takeAllFromShelf(int shelfIndex) {
        Item shelf = shelves.get(shelfIndex);
        return takeFromShelf(shelfIndex, shelf.getAmount());
    }

    Item.Type chooseProduct() {
        Item.Type[] types = Item.Type.values();
        for (int i = 0; i < types.length; i++) {
            Log.println(Log.LIGHT_BLUE, i + ". " + types[i]);
        }
        Log.prompt("Product number: ");
        int choice = Console.readChoice();
        if (choice < 0 || choice >= types.length) {
            Log.error("Invalid product");
            return null;
        }
        return types[choice];
    }

    // Find the shelf for a type of Item
    int findShelf(Item.Type type) {
        for (int i = 0; i < shelves.size(); i++) {
            Item shelf = shelves.get(i);
            if (!shelf.isEmpty() && shelf.getType() == type) return i;
        }
        return -1;
    }

    List<Integer> findAllShelves(Item.Type type) {
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i < shelves.size(); i++) {
            Item shelf = shelves.get(i);
            if (!shelf.isEmpty() && shelf.getType() == type)
                res.add(i);
        }
        return res;
    }

    public boolean hasProducts() {
        for (Item shelf : shelves) {
            if (!shelf.isEmpty()) return true;
        }
        return false;
    }
    public void setRating(int r) {
        rating = r;
    }

    public boolean hasOnShelf(Item.Type type) {
        return findShelf(type) >= 0;
    }

    public void takeOne(Item.Type type) {
        takeFromShelf(findShelf(type), 1);
    }

    public void applyFeedback(double averageSatisfaction) {
        double change = (averageSatisfaction - 60) / 100;
        rating = Math.clamp(rating + change * 0.4, 1.0, 5.0);
        popularity = Math.clamp(popularity + (int) Math.round(change * 25), 0, 100);
        statusChanged.run();
    }

    public void addPriceSkips(Item.Type type) {
        priceSkips.put(type,getPriceSkips(type) + 1);
    }

    public int getPriceSkips(Item.Type type) {
        return priceSkips.getOrDefault(type,0);
    }

    public void openMenu() {
        while (true) {
            Log.clear();

            Log.heading("Supermarket");
            Log.option(1, "View stock");
            Log.option(2, "Purchase items");
            Log.option(3, "Set sell price");
            Log.option(4, "View shelves");
            Log.option(5, "Fill shelf");
            Log.option(6, "Empty shelf into stock");
            Log.option(7, "Buy Shelf (%d/%d)".formatted(countShelves(), MAX_SHELVES));
            Log.option(0, "Back");
            Log.println();

            Log.prompt("Enter your action: ");
            switch (Console.readChoice()) {
                case 1 -> {
                    boolean anyStock = false;
                    Log.println(Log.CYAN, "--- Backroom Stock ---");
                    for (Item.Type type : Item.Type.values()) {
                        if (getStock(type) > 0) {
                            Log.println(String.format("%s | Backroom: %d | Sell price: $%.2f",
                                    type, getStock(type), getSellPrice(type)));
                            anyStock = true;
                        }
                    }
                    if (!anyStock) {
                        Log.println(Log.LIGHT_YELLOW, "You have no stock yet!");
                    }
                    Console.pass();
                }
                case 2 -> {
                    Item.Type type = chooseProduct();
                    if (type == null) {
                        Console.pass();
                        continue;
                    }
                    Log.prompt(String.format("Quantity to buy at $%.2f each: ", type.getMarketPrice()));
                    int quantity = Console.readChoice();
                    if (quantity > 0 && purchaseItems(new Item(type, quantity))) {
                        Log.success("Added to backroom stock.");
                    } else {
                        Log.error("Invalid stock quantity.");
                    }
                    Console.pass();
                }
                case 3 -> {
                    Item.Type type = chooseProduct();
                    if (type == null) {
                        Console.pass();
                        continue;
                    }
                    Log.prompt("New sell price: ");
                    try {
                        setSellPrice(type, Double.parseDouble(Console.nextLine()));
                        Log.success("Price updated for " + type + ".");
                        Console.pass();
                    } catch (IllegalArgumentException e) {
                        Log.error("Enter a valid price.");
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
                        continue;
                    }
                    Log.prompt("Shelf number: ");
                    int shelf = Console.readChoice() - 1;
                    Log.prompt("Quantity to move: ");
                    int quantity = Console.readChoice();
                    if (fillShelf(shelf, type, quantity)) {
                        Log.success("Shelf filled.");
                    } else {
                        Log.error("Invalid shelf number, product, stock, or capacity.");
                    }
                    Console.pass();
                }
                case 6 -> {
                    Log.prompt("Shelf number: ");
                    if (emptyShelf(Console.readChoice() - 1)) {
                        Log.success("Moved shelf items into stock.");
                    } else {
                        Log.error("Could not empty that shelf.");
                    }
                    Console.pass();
                }
                case 7 -> {
                    if (countShelves() >= MAX_SHELVES) {
                        Log.error("Shelf limit reached (" + MAX_SHELVES + ").");
                        Console.pass();
                        continue;
                    }
                    Log.println(Log.LIGHT_YELLOW, "Cost: $%,.2f".formatted(nextShelfPrice()));
                    Log.prompt("Are you sure you want to buy a shelf? (y/n): ");
                    if (Console.nextLine().equalsIgnoreCase("y")) {
                        buyShelf();
                        Log.success("Added a shelf.");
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
                    Log.error("Invalid choice");
                    Console.pass();
                }
            }
        }
    }
    public Hiring getHiring() {
        return hiring;
    }
    public void employeesWork() {       // WHAT HAPPENS AT THE END OF THE DAY
        for (Employee e : hiring.getEmployees()) {
            balance -= e.getSalary();

            switch (e.getType()) {
                case CASHIER: e.setSkillLevel(e.getSkillLevel() + 1); break;
                case SECURITY: e.setSkillLevel(e.getSkillLevel() + 1); break;
                case RESTOCKER: e.setSkillLevel(e.getSkillLevel() + 1); break;
                case CLEANER: e.setSkillLevel(e.getSkillLevel() + 1); break;
            }
        }
    }


    public void increaseRating() {            // INCREASE THE RATING BASED ON HOW GOOD THE EMPLOYEE IS
        for (Employee e : hiring.getEmployees()) {

            double skill = e.getSkillLevel();
            switch (e.getType()) {
                case CASHIER: setRating((int) (rating + (skill * 0.5))); break;     // BETTER CASHIER
                case SECURITY: setRating((int) (rating + (skill * 0.5))); break;     // SAFER STORE
                case RESTOCKER: setRating((int) (rating + (skill * 0.5))); break;   // MORE THINGS
                case CLEANER: setRating((int) (rating + (skill * 0.5))); break;    // CLEANER STORE
            }
        }
    }

}
