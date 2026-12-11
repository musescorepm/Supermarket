import tool.Rand;

import java.util.ArrayList;
import java.util.Optional;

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

    public void setName(String name) {
        this.name = name;
    }

    public void enterSupermarket() {
        System.out.println(name + " entered Supermarket");
    }

    public void exitSupermarket() {
        // Journal integration

        double sales = 0;
        double cogs = 0;

        for (Item item2 : bought) {
            sales += item2.getAmount() * Supermarket.getSellPrice(item2.getType());
            cogs += item2.getAmount() * item2.getType().getMarketPrice();
        }

        Journal.addEntry(new Transaction("Cash", "Sale Income", sales, 1));
        Journal.addEntry(new Transaction("Cost of Goods Sold", "Merchandise Inventory", cogs, 1));

        //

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

    public void pay() {
        // Add transaction

    }
    public double demand(Item.Type type, Supermarket store) {
        double ratio = Supermarket.getSellPrice(type) / type.getMarketPrice();

        if (ratio <= 1) {
            return 100;
        }
        return Math.max(0,100 - (ratio - 1) * 100);
    }
}
