import tool.Log;
import java.util.ArrayList;
import java.util.List;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.random.RandomGenerator;

public class Customer {
    public enum Type { GENERAL, VIP, THIEF, CHILDREN, RICH, ALIEN }

    // Slight chance to choose something unavailable
    // This encourages player to buy more types of items
    private static final double OFF_SHELF_CHANCE = 0.10;

    private final String name;
    private final double budget;
    private final List<Item.Type> wishlist = new ArrayList<>();
    private final EnumMap<Item.Type, Double> priceLimits = new EnumMap<>(Item.Type.class);
    private double spending;
    private double cost;
    private double points;
    private int purchased;
    private final List<String> feedback = new ArrayList<>();

    Customer(int number, Supermarket store, RandomGenerator random) {
        name = "Customer #" + number;

        // Customers spend more money when the shop is good
        // P/25 + R*10
        int reputationBonus = store.getPopularity() / 25 + (int) store.getRating() * 10;
        budget = random.nextInt(10, 18 + reputationBonus);

        // Each costumer has an expected price for each product
        for (Item.Type type : Item.Type.values()) {
            double limit = type.getMarketPrice() * random.nextDouble(0.90, 1.50);
            priceLimits.put(type, Math.min(budget, Math.round(limit * 100) / 100.0));
        }

        int wishes = random.nextInt(2, 5 + reputationBonus / 4);
        boolean stocked = store.hasProducts();
        double remaining = budget;
        for (int i = 0; i < wishes; i++) {
            List<Item.Type> available = new ArrayList<>();
            List<Item.Type> missing = new ArrayList<>();
            for (Item.Type type : Item.Type.values()) {
                if (priceLimits.get(type) > remaining) continue;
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
            remaining -= priceLimits.get(wish);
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

    public void shop(Supermarket store) {
        EnumSet<Item.Type> skipped = EnumSet.noneOf(Item.Type.class);
        for (Item.Type wish : wishlist) {
            if (skipped.contains(wish)) continue;
            double price = store.getSellPrice(wish);
            double limit = priceLimits.get(wish);
            double ratio = price / wish.getMarketPrice();
            double total = spending + price;
            if (!store.hasOnShelf(wish)) {
                skip(skipped, wish, "out of stock", Log.LIGHT_RED);
                feedback.add("Severe shortage of stock! I looked for " + wish + ", but the shelf was empty.");
                feedback.add("Please restock " + wish + " before my next visit.");
            } else if (price > limit) {
                store.addPriceSkips(wish);
                skip(skipped, wish, "$%.2f exceeded my $%.2f limit".formatted(price, limit), Log.LIGHT_YELLOW);
                feedback.add("I left %s on the shelf at $%.2f. It is so expensive! ".formatted(wish, price));
                feedback.add("I usually pay closer to $%.2f for %s.".formatted(limit, wish));
            } else if (total > budget + 0.000001) {
                skip(skipped, wish, "only $%.2f left".formatted(budget - spending), Log.LIGHT_YELLOW);
                feedback.add("Items are too expensive! I had to leave " + wish + " behind to stay within my budget.");
            } else {
                store.takeOne(wish);
                spending = total;
                cost += wish.getMarketPrice();
                purchased++;
                points += Math.clamp(90 + (1 - ratio) * 60, 0, 100);
                Log.println("%s picked up %s for $%.2f.".formatted(
                        customerLabel(), Log.color(Log.LIGHT_BLUE, wish.toString()), price));
            }
        }
    }

    private void skip(EnumSet<Item.Type> skipped, Item.Type wish, String reason, String color) {
        skipped.add(wish);
        Log.println("%s skipped %s (%s).".formatted(customerLabel(), wish, Log.color(color, reason)));
    }

    public Message review(int day, RandomGenerator random) {
        int stars = 1 + (int) Math.round(getSatisfaction() / 25);
        List<String> comments = new ArrayList<>(feedback);
        if (purchased == wishlist.size()) {
            comments.add("Everything on my list was in stock. Nice store!");
            comments.add("I came for " + wishlist.getFirst() + " and found everything else I needed too.");
            comments.add("My whole list came to $%.2f. That's a good trip.".formatted(spending));
        } else if (purchased == 0) {
            comments.add("Worst experience! I left empty-handed. I'll have to try another store today.");
        } else {
            comments.add("I got %d of the %d items on my list. I'll need to go to another store.".formatted(
                    purchased, wishlist.size()));
        }
        if (spending < cost - 0.005) {
            comments.add("I saved $%.2f compared with market prices!".formatted(cost - spending));
            if (spending < cost * 0.8)
                comments.add("You’re selling these so cheaply—won’t you actually end up losing money?");
        }
        else if (spending >= (cost + 0.005) * 1.2) {
            comments.add("A bit expansive! I won't visit this store very often.");
        }
        else if (spending >= (cost + 0.005) * 1.5) {
            comments.add("Unscrupulous merchants! Are your fruits made of gold? Never visit again!");
        }
        String comment = comments.get(random.nextInt(comments.size()));
        return new Message(day, name, "Review", "Shopping experience: " + stars + "/5 stars", comment);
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
