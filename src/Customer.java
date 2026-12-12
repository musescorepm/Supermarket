import tool.Rand;

import java.util.ArrayList;
import java.util.Optional;
import java.util.Random;

public class Customer {
    // TODO: Only general customers for now!
    public enum Type {
        GENERAL,
        VIP,
        THIEF,
        CHILDREN,
        RICH,
        ALIEN
    }

    private Type type;
    private String name;
    private double budget;  // How much money they plan to spend

    private ArrayList<Item> bought;
    private double budgetLeft;
    private double satisfaction;  // 0-100
    private Announcement announcement = new Announcement();

    ArrayList<Item.Type> wishlist = new ArrayList<>();
    Random rand = new Random();

    public Customer(Type type, String name, double budget) {
        this.type = type;
        this.name = name;
        this.budget = budget;

        this.bought = new ArrayList<>();
        this.budgetLeft = budget;
        this.satisfaction = 100.;
    }

    public Type getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public double getSatisfaction(Announcement announcement, int day) {
        if (wishlist.isEmpty()) {
            return satisfaction;
        }

        double currentSatisfaction = 100.0;

        for (Item.Type wantedType : wishlist) {
            // 1. Check if the item was actually bought
            boolean wasBought = false;
            for (Item item : bought) {
                if (item.getType() == wantedType && item.getAmount() > 0) {
                    wasBought = true;
                    break;
                }
            }

            if (!wasBought) {
                currentSatisfaction -= 25.0;
                announcement.addMessage(new Message(day, name, "Complain", "STOCK",
                    "A Customer complains that you have run out of " + wantedType + "!"));
            }

            // 2. Check if the price is too expensive (1.5x market price)
            double maxFairPrice = wantedType.getMarketPrice() * 1.5;
            double actualSellPrice = Supermarket.getSellPrice(wantedType);

            if (actualSellPrice <= maxFairPrice) {
                currentSatisfaction += 5.0;
            } else {
                currentSatisfaction -= 15.0;
                String complains = "A Customer complains that " + wantedType + " is too expensive! The customer gives you a bad rating!";
                announcement.addMessage(new Message(day, name, "Complain", "Price", complains));
            }
        }

        this.satisfaction = Math.max(0.0, Math.min(100.0, currentSatisfaction));
        return this.satisfaction;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void enterSupermarket() {
        System.out.println(name + " entered Supermarket");
        int want = rand.nextInt(14); // Generates 0 to 13

        switch (want) {
            case 0 -> wishlist.add(Item.Type.CUCUMBER);
            case 1 -> wishlist.add(Item.Type.CARROT);
            case 2 -> wishlist.add(Item.Type.TOMATO);
            case 3 -> wishlist.add(Item.Type.POTATO);
            case 4 -> wishlist.add(Item.Type.CABBAGE);
            case 5 -> wishlist.add(Item.Type.PUMPKIN);
            case 6 -> wishlist.add(Item.Type.WHEAT);
            case 7 -> wishlist.add(Item.Type.BEET_ROOT);
            case 8 -> wishlist.add(Item.Type.SUGAR_CANE);
            case 9 -> wishlist.add(Item.Type.APPLE);
            case 10 -> wishlist.add(Item.Type.WATERMELON);
            case 11 -> wishlist.add(Item.Type.ORANGE);
            case 12 -> wishlist.add(Item.Type.STRAWBERRY);
            case 13 -> wishlist.add(Item.Type.BLUEBERRY);
        }
    }

    public void exitSupermarket(Supermarket store) {
        // George Journal Integration
        double sales = 0;
        double cogs = 0;

        for (Item item2 : bought) {
            sales += item2.getAmount() * Supermarket.getSellPrice(item2.getType());
            cogs += item2.getAmount() * item2.getType().getMarketPrice();
        }

        if (sales > 0) {
            // 1. Add the money to your supermarket's cash balance
            store.setBalance(store.getBalance() + sales);

            // 2. Log the accounting entries in George's Journal
            Journal.addEntry(new Transaction("Cash", "Sale Income", sales, 1));
            Journal.addEntry(new Transaction("Cost of Goods Sold", "Merchandise Inventory", cogs, 1));
        }

        System.out.println(name + " left Supermarket");
    }

    public boolean buyItem(ArrayList<Item> shelves, Supermarket store) {
        Optional<Item> item = Rand.pickRandom(shelves);
        if (item.isEmpty() || item.get().isEmpty()) {
            return false;
        }

        double chance = demand(item.get().getType(), store);
        if (Math.random() * 100 >= chance) {
            return false;
        }
        item.get().changeAmount(-1);
        for (Item item2 : bought) {
            if (item2.sameType(item.get())) {
                item2.changeAmount(1);
                return true;
            }
        }
        bought.add(new Item(item.get().getType()));
        return true;
    }

    public void makeComment() {
        // This can be added to message system
        // This effects the rating
    }

    public void pay(ArrayList<Item> shelves, Supermarket store) {
        for (Item.Type wantedType : wishlist) {
            for (Item shelf : shelves) {
                // Find a shelf with the wanted item that isn't empty
                if (!shelf.isEmpty() && shelf.getType() == wantedType) {
                    double price = Supermarket.getSellPrice(wantedType);
                    double chance = demand(wantedType, store);

                    // Check if customer can afford it and accepts the price
                    if (budgetLeft >= price && Math.random() * 100 < chance) {
                        shelf.changeAmount(-1); // Removes 1 item from your store shelf
                        budgetLeft -= price;    // Deducts from customer's wallet

                        // Adds 1 item to the customer's cart ('bought')
                        boolean alreadyInCart = false;
                        for (Item item : bought) {
                            if (item.getType() == wantedType) {
                                item.changeAmount(1);
                                alreadyInCart = true;
                                break;
                            }
                        }
                        if (!alreadyInCart) {
                            bought.add(new Item(wantedType, 1));
                        }
                    }
                    break; // Stop looking for this item once found
                }
            }
        }
    }

    public double demand(Item.Type type, Supermarket store) {
        double ratio = Supermarket.getSellPrice(type) / type.getMarketPrice();

        if (ratio <= 1) {
            return 100;
        }
        return Math.max(0,100 - (ratio - 1) * 100);
    }
}
