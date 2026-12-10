public class Supermarket2 {
    // NOTE: The ID for each product is the same as the index of the following arrays: sellPrice, timesBought, and backroomStock
    // For example, the ID 0 refers to item cucumber, at the 0 index of timesBought, that refers to cucumber's timesBought
    // THE SHELF'S ID AND ITEM'S ID ARE DIFFERENT because if the cucumber is on index 0, it won't nessarily be on the shelf array index 0.

    private String name;
    private double deposit;
    private double rating;
    private int cleanliness;

    private double buyPrice;
    private boolean isPopular;
    public Shelf[] shelves;
    public Journal journal;

    private static double[] marketPrice = {1.99,1.50,2.99,1.99,3.50,7.99,0.99,2.50,2.99,4.50,9.99,4.99,4.99,5.99};
    private static double[] sellPrice = new double[14];
    private static int[] timesBought = new int[14];
    private static int[] backroomStock = new int[14];

    public Supermarket2(String name, double deposit, double rating, int cleanliness, Journal journal) {
        this.name = name;
        this.deposit = deposit;
        this.rating = rating;
        this.cleanliness = cleanliness;
        this.journal = journal;

        shelves = new Shelf[3];
        for (int i = 0; i < shelves.length; i++) {
            shelves[i] = new Shelf();
            // As soon as the game starts, the player starts with 3 shelves
        }
    }

    public Supermarket2() {
        shelves = new Shelf[3];
        for (int i = 0; i < shelves.length; i++) {
            shelves[i] = new Shelf();
            // As soon as the game starts, the player starts with 3 shelves
        }
    }


    public static double getMarketPrice(String item) {
        switch (item) {
            case ("cucumber"): return marketPrice[0];
            case ("carrot"): return marketPrice[1];
            case ("tomato"): return marketPrice[2];
            case ("potato"): return marketPrice[3];
            case ("cabbage"): return marketPrice[4];
            case ("pumpkin"): return marketPrice[5];
            case ("wheat"): return marketPrice[6];
            case ("beet root"): return marketPrice[7];
            case ("sugar cane"): return marketPrice[8];
            case ("apple"): return marketPrice[9];
            case ("watermelon"): return marketPrice[10];
            case ("orange"): return marketPrice[11];
            case ("strawberry"): return marketPrice[12];
            case ("blueberry"): return marketPrice[13];
        }
        return 0;
    } // Get the market price of an item


    public void setSellPrice(int ID, double p) {                  // Set the price for items
        if (p > 0.0) {
            sellPrice[ID] = p;
        } else {
            System.out.println("Price can't be negative or free");
        }
    }  // Set the sell price for the customer to buy

    public boolean isPopular(int ID) {         // Checks if an item is popular
        return timesBought[ID] >= 30;
    }

    public static double getSellPrice(int ID) {     // Get the sell price of an item
        return sellPrice[ID];
    }

    public double getDeposit() {
        return deposit;
    }

    public void setRatings(int r) {
        if (r >= 1 && r <= 5) {
            rating = r;
        }
    }

    public double sell(int ID, int quantity) {               // First it checks which shelf is the object you are trying to sell on, then that item's stock gets reduced by the quantity, finally it returns the money.
        Shelf s = null;
        for (int i = 0; i < shelves.length; i++) {
            if (shelves[i].getItemID() == ID) {
                s = shelves[i];
                break;
            }
        }
        int sold = Math.min(s.getStock(),quantity);
        s.setStock(s.getStock() - quantity);
        timesBought[ID] += quantity;

        // Journal integration

        journal.addEntry(new Transaction("Cash", "Sale Income", sold * sellPrice[ID], 1));
        journal.addEntry(new Transaction("Cost of Goods Sold", "Merchandise Inventory", sold * getMarketPrice(Shelf.getItemStr(ID)), 1));

        //

        return sold * sellPrice[ID];
    }

    public double getRating() {
        return rating;
    }

    public void purchaseItems(int ID, int amount) {                // Buy stuff from farm
        if (deposit <= amount * buyPrice) {
            backroomStock[ID] += amount;
        } else {
            System.out.println("You don't have enough money");
        }

        // Journal integration

        journal.addEntry(new Transaction(Shelf.getItemStr(ID), "Cash", amount * buyPrice, 1));

        //
    }

    public void reduceCustomer() {                            // If a popular item has no stocks, customers reduce
        for (int id = 0; id < Shelf.NUM_ITEMS; id++) {
            if (isPopular(id) && shelves[id].getStock() == 0 ) {
                // reduce customer
            }
        }
    }

    public void addShelf() {                      // Add shelves
        if (shelves.length >= Shelf.MAX_STOCK) {
            System.out.println("Shelves is full");

            double price = Shelf.getShelfPrice();
            if (deposit <= price) {
                System.out.println("You don't have enough money");
            }

            Shelf[] newShelf = new Shelf[shelves.length + 1];
            for (int i = 0; i < shelves.length; i++) {
                newShelf[i] = shelves[i];
            }
            newShelf[newShelf.length - 1] = new Shelf();
            shelves = newShelf;

        }
    }
    public int getStock(int ID) {              // Returns the amount of stock on a certain Shelf
        return shelves[ID].getStock();
    }

    public void fillShelf(int shelfID, int amount, int itemID) {   // Fill shelf with items
        if (shelves[shelfID].getStock() < Shelf.MAX_STOCK) {
            System.out.println("The Shelf has been filled");
        }
        if (shelves[shelfID].getItemID() <= 0) {
            shelves[shelfID].setItemID(itemID);
        } else if (shelves[shelfID].getItemID() != itemID) {
            System.out.println("This shelf has something else");
        } else {
            backroomStock[itemID] -= amount;
            shelves[shelfID].addStock(amount);
        }
        // First it checks the amount of stuff on the shelf you are trying to fill. getItemID <= 0 means the shelf is empty, if the shelf is empty, it sets the item you are trying to put on (ID) on that shelf. If the shelf has something else, it will warn you. If conditions allow, the shelf will finally add stock.
        // The shelf needs to know which item is on there and which shelf is the item on, so the sell method can work properly.
    }

    public void emptyShelf(int ID) {
        shelves[ID].setStock(0);
    }

    public void setDeposit(double deposit) {
        this.deposit = deposit;
    }

}