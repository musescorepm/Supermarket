import java.util.ArrayList;
import java.util.EnumMap;

public class Supermarket {
    private static final int INIT_SHELVES = 3;
    public static final int SHELF_CAPACITY = 20;

    private double balance = -50_000.;
    private double rating = 3.;
    private double cleanliness = 100;  // 0-100
    private int popularity = 0;
    private final ArrayList<Item> shelves = new ArrayList<>();
    private final EnumMap<Item.Type, Integer> stock = new EnumMap<>(Item.Type.class);
    private final EnumMap<Item.Type, Double> sellPrice = new EnumMap<>(Item.Type.class);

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

    public double getSellPrice(Item.Type type) {
        return sellPrice.get(type);
    }

    public boolean purchaseItems(Item item) {
        if (item.getType() == Item.Type.NONE || item.getAmount() <= 0 || !addStock(item)) {
            return false;
        }
        balance -= item.getType().getMarketPrice() * item.getAmount();
        return true;
    }

    private boolean addStock(Item item) {
        long total = (long) getStock(item.getType()) + item.getAmount();
        stock.put(item.getType(), (int) total);
        return true;
    }

    public void newShelf() {
        shelves.add(new Item());
    }

    public void buyShelf() {
        // TODO: This should be called in Upgrades!
        newShelf();
    }

    public boolean fillShelf(int shelfIndex, Item.Type type, int quantity) {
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
        if (shelfIndex < 0 || shelfIndex >= shelves.size()) return false;
        Item shelf = shelves.get(shelfIndex);
        if (shelf.isEmpty() || !addStock(shelf)) return false;
        shelves.set(shelfIndex, new Item());
        return true;
    }
}
