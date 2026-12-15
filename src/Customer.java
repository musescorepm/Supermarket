import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

public class Customer {
    public enum Type { GENERAL, VIP, THIEF, CHILDREN, RICH, ALIEN }

    // Slight chance to choose something unavailable
    // This encourages player to buy more types of items
    private static final double OFF_SHELF_CHANCE = 0.10;

    private final String name;
    private final double budget;
    private final List<Item.Type> wishlist = new ArrayList<>();
    private final List<Item.Type> remainingWishes = new ArrayList<>();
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
            double limit = type.getMarketPrice() * random.nextDouble(0.95, 1.8);
            priceLimits.put(type, Math.min(budget, limit));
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
        remainingWishes.addAll(wishlist);
        // Shuffle the wishes
        Collections.shuffle(remainingWishes);
    }

    public Type getType() {
        // TODO: Add more types
        return Type.GENERAL;
    }

    public double getSatisfaction() {
        return wishlist.isEmpty() ? 0 : points / wishlist.size();
    }

    // Get next shelf for wishlist
    // If there are multiple shelves, pick a random one
    int nextShelf(Supermarket store) {
        for (Item.Type wish : remainingWishes) {
            var shelves = store.findAllShelves(wish);
            if (!shelves.isEmpty()) {
                int randomIndex = ThreadLocalRandom.current().nextInt(shelves.size());
                return shelves.get(randomIndex);
            }
        }
        return -1;
    }

    boolean carrying() {
        return purchased > 0;
    }

    void shopAt(Supermarket store, int shelf) {
        EnumSet<Item.Type> skipped = EnumSet.noneOf(Item.Type.class);
        var wishes = remainingWishes.iterator();
        while (wishes.hasNext()) {
            Item.Type wish = wishes.next();
            boolean available = store.hasOnShelf(wish);
            if (available) {
                if (shelf < 0) continue;
                Item item = store.getItem(shelf);
                if (item.isEmpty() || item.getType() != wish) continue;
            }
            wishes.remove();
            if (skipped.contains(wish)) continue;
            double price = store.getSellPrice(wish);
            double limit = priceLimits.get(wish);
            double ratio = price / wish.getMarketPrice();
            double total = spending + price;
            if (!available) {
                skipped.add(wish);
                feedback.add("Severe shortage of stock! I looked for " + wish + ", but the shelf was empty.");
                feedback.add("Please restock " + wish + " before my next visit.");
            } else if (price > limit) {
                store.addPriceSkips(wish);
                skipped.add(wish);
                feedback.add("I left %s on the shelf at $%.2f. It is so expensive! ".formatted(wish, price));
                feedback.add("I usually pay closer to $%.2f for %s.".formatted(limit, wish));
            } else if (total > budget + 0.000001) {
                skipped.add(wish);
                feedback.add("Items are too expensive! I had to leave " + wish + " behind to stay within my budget.");
            } else {
                store.takeFromShelf(shelf, 1);
                spending = total;
                cost += wish.getMarketPrice();
                purchased++;
                points += Math.clamp(90 + (1 - ratio) * 60, 0, 100);
            }
        }
    }

    public Message review(int day, RandomGenerator random) {
        int stars = 1 + (int) Math.round(getSatisfaction() / 25);
        List<String> comments = new ArrayList<>(feedback);
        boolean complete = purchased > 0 && purchased == wishlist.size();
        if (!complete) stars = Math.min(stars, 4);
        if (stars == 5) {
            comments.add("Everything on my list was in stock. Nice store!");
            comments.add("I came for " + wishlist.getFirst() + " and found everything else I needed too.");
            comments.add("My whole list came to $%.2f. That's a good trip.".formatted(spending));
        } else if (complete) {
            comments.add("I got everything on my list, but the prices were higher than I expected.");
        } else if (purchased == 0) {
            comments.add("Worst experience! I left empty-handed. I'll have to try another store today.");
        } else {
            comments.add("I got %d of the %d items on my list. I'll need to go to another store.".formatted(
                    purchased, wishlist.size()));
        }
        if (stars == 5 && spending < cost - 0.005) {
            comments.add("I saved $%.2f compared with market prices!".formatted(cost - spending));
            if (spending < cost * 0.8)
                comments.add("You’re selling these so cheaply—won’t you actually end up losing money?");
        }
        else if (stars < 5 && spending >= (cost + 0.005) * 1.2) {
            comments.add("A bit expensive! I won't visit this store very often.");
        }
        String comment = comments.get(random.nextInt(comments.size()));
        return new Message(day, name, "Review", "Shopping experience: " + stars + "/5 stars", comment);
    }

    public double pay(Supermarket store) {
        if (spending > 0) {
            store.checkout(spending, cost);
        }
        return spending;
    }

}
