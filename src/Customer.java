import tool.Log;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

public class Customer {
    public enum Type { GENERAL, VIP, THIEF, CHILDREN, RICH, ALIEN }

    // Slight chance to choose something unavailable
    // This encourages player to buy more types of items
    private static final double OFF_SHELF_CHANCE = 0.10;

    private final String name;
    private final double budget;
    private final List<Item.Type> wishlist = new ArrayList<>();
    private double spending;
    private double cost;
    private double points;

    Customer(int number, Supermarket store, RandomGenerator random) {
        name = "Customer #" + number;

        // Customers spend more moeny when the shop is good
        // P/25 + R*10
        int reputationBonus = store.getPopularity() / 25 + (int) store.getRating() * 10;
        budget = random.nextInt(10, 18 + reputationBonus);

        int wishes = random.nextInt(2, 5 + reputationBonus / 4);
        boolean stocked = store.hasProducts();
        double remaining = budget;
        for (int i = 0; i < wishes; i++) {
            List<Item.Type> available = new ArrayList<>();
            List<Item.Type> missing = new ArrayList<>();
            for (Item.Type type : Item.Type.values()) {
                if (type.getMarketPrice() > remaining) continue;
                if (store.hasOnShelf(type)) available.add(type);
                else missing.add(type);
            }
            if (available.isEmpty() && (stocked || missing.isEmpty())) break;

            List<Item.Type> choices = available;
            if (available.isEmpty() || (!missing.isEmpty() && random.nextDouble() < OFF_SHELF_CHANCE)) {
                choices = missing;
            }

            Item.Type wish = choices.get(random.nextInt(choices.size()));
            wishlist.add(wish);
            remaining = remaining - wish.getMarketPrice();
        }
    }

    public Type getType() {
        // TODO: Add more types
        return Type.GENERAL;
    }

    public double getSatisfaction() {
        return points / wishlist.size();
    }

    private String customerLabel() {
        return Log.color(Log.CYAN, name);
    }

    public void enter() {
        Log.println("%s entered with $%.2f and wants %s.".formatted(
                customerLabel(), budget, Log.color(Log.LIGHT_BLUE, wishlist.toString())));
    }

    public void shop(Supermarket store, RandomGenerator random) {
        for (Item.Type wish : wishlist) {
            double price = store.getSellPrice(wish);
            double ratio = price / wish.getMarketPrice();
            double total = spending + price;
            if (!store.hasOnShelf(wish)) {
                Log.println("%s %s %s.".formatted(
                        customerLabel(), Log.color(Log.LIGHT_RED, "couldn't find"), wish));
            } else if (total > budget ) {
                Log.println("%s %s %s at $%.2f.".formatted(
                        customerLabel(), Log.color(Log.LIGHT_YELLOW, "passed on"), wish, price));
            } else if ( random.nextDouble() < ratio - 1) {
                store.addPriceSkips(wish);
                Log.println("%s %s %s at $%.2f.".formatted(
                        customerLabel(), Log.color(Log.LIGHT_YELLOW, "passed on"), wish, price));
            } else {
                // Found item
                store.resetPriceSkips(wish);
                store.takeOne(wish);
                spending = total;
                cost += wish.getMarketPrice();
                // The lower the price (compared to MP), the more points
                points += Math.clamp(90 + (1 - ratio) * 60, 0, 100);
                Log.println("%s picked up %s for $%.2f.".formatted(
                        customerLabel(), Log.color(Log.LIGHT_BLUE, wish.toString()), price));
            }
        }
    }

    public double pay(Supermarket store) {
        if (spending > 0) {
            store.checkout(spending, cost);
            Log.println("%s %s.".formatted(
                    customerLabel(), Log.color(Log.LIGHT_GREEN, "paid $%.2f".formatted(spending))));
        }
        return spending;
    }

    public void leave() {
        double score = getSatisfaction();
        String departure = spending == 0 ? Log.color(Log.LIGHT_RED, "left empty handed") : "left";
        Log.println("%s %s. Satisfaction: %s".formatted(
                customerLabel(), departure,
                Log.satisfaction(score, "%.0f/100".formatted(score))));
    }
}
