import java.util.ArrayList;
import java.util.EnumMap;
import tool.Console;
import tool.Log;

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
        rating += satisfy;
    }

    public void openMenu() {
        while (true) {
            Log.clear();

            Log.println("1. View stock");
            Log.println("2. Purchase items");
            Log.println("3. Set sell price");
            Log.println("4. View shelves");
            Log.println("5. Fill shelf");
            Log.println("6. Empty shelf into stock");
            Log.println("7. Buy Shelf");
            Log.println("0. Back");
            Log.println();

            Log.print("Enter your action: ");
            switch (Console.readChoice()) {
                case 1 -> {
                    boolean anyStock = false;
                    for (Item.Type type : Item.Type.values()) {
                        if (type != Item.Type.NONE && getStock(type) > 0) {
                            Log.println(String.format("%s | Backroom: %d | Sell price: $%.2f",
                                    type, getStock(type), getSellPrice(type)));
                            anyStock = true;
                        }
                    }
                    if (!anyStock) {
                        Log.println("You have no stock yet!");
                    }
                    Console.pass();
                }
                case 2 -> {
                    Item.Type type = chooseProduct();
                    Log.print(String.format("Quantity to buy at $%.2f each: ", type.getMarketPrice()));
                    int quantity = Console.readChoice();
                    if (purchaseItems(new Item(type, quantity))) {
                        Log.println("Added to backroom stock.");
                    } else {
                        Log.println("Invalid stock quantity.");
                    }
                    Console.pass();
                }
                case 3 -> {
                    Item.Type type = chooseProduct();
                    Log.print("New sell price: ");
                    try {
                        setSellPrice(type, Double.parseDouble(Console.nextLine()));
                        Log.println("Price updated.");
                        Console.pass();
                    } catch (IllegalArgumentException e) {
                        Log.println("Enter a valid price.");
                    }
                }
                case 4 -> {
                    for (int i = 0; i < countShelves(); i++) {
                        Item item = getItem(i);
                        Log.println("Shelf " + (i + 1) + ": " + item.getType() + " x " + item.getAmount());
                    }
                    Console.pass();
                }
                case 5 -> {
                    Item.Type type = chooseProduct();
                    Log.print("Shelf number: ");
                    int shelf = Console.readChoice() - 1;
                    Log.print("Quantity to move: ");
                    int quantity = Console.readChoice();
                    Log.println(fillShelf(shelf, type, quantity)
                            ? "Shelf filled." : "Invalid shelf number, product, stock and capacity.");
                    Console.pass();
                }
                case 6 -> {
                    Log.print("Shelf number: ");
                    Log.println(emptyShelf(Console.readChoice() - 1)
                            ? "Moved shelf items into stock." : "Could not empty that shelf.");
                    Console.pass();
                }
                case 7 -> {
                    Log.println("Cost: $10,000");
                    Log.print("Are you sure you want to buy a shelf? (y/n): ");
                    if (Console.nextLine().equalsIgnoreCase("y")) {
                        balance -= 10_000;
                        newShelf();
                        Log.println("Added a shelf.");
                        Log.println("You have " + countShelves() + " shelves now.");
                    } else {
                        Log.println("Cancelled.");
                    }
                    Console.pass();
                }
                case 0 -> {
                    return;
                }
                default -> Log.println("Invalid choice");
            }
        }
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }
}
