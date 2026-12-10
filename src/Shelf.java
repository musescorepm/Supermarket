public class Shelf {


    private int stock;
    private int itemID = -1;
    private static double shelfPrice = 100;


    private static final int CUCUMBER = 0;
    private static final int CARROT = 1;
    private static final int TOMATO = 2;
    private static final int POTATO = 3;
    private static final int CABBAGE = 4;
    private static final int PUMPKIN = 5;
    private static final int WHEAT = 6;
    private static final int BEETROOT = 7;
    private static final int SUGARCANE = 8;
    private static final int APPLE = 9;
    private static final int WATERMELON = 10;
    private static final int ORANGE = 11;
    private static final int STRAWBERRY = 12;
    private static final int BLUEBERRY = 13;


    public static final int MAX_STOCK = 20;
    public static final int NUM_ITEMS = 14;


    public static String getItemStr(int ID) {
        switch (ID) {
            case 0: return "cucumber";
            case 1: return "carrot";
            case 2: return "tomato";
            case 3: return "potato";
            case 4: return "cabbage";
            case 5: return "pumpkin";
            case 6: return "wheat";
            case 7: return "beet root";
            case 8: return "sugar cane";
            case 9: return "apple";
            case 10: return "watermelon";
            case 11: return "orange";
            case 12: return "strawberry";
            case 13: return "blueberry";
        }
        return "Invalid ID";
    }     // Return the item in String from the ID


    public void addStock(int amount) {                // Add stock on the shelf
        int added = Math.min(amount, MAX_STOCK - amount);
        stock += added;
    }
    public void removeStock(int amount) {
        int removed = Math.min(amount,stock);
        stock -= removed;
    }


    public int getStock() {
        return stock;
    }
    public void setStock(int a) {
        stock = a;
    }
    public int getItemID() {
        return itemID;
    }
    public static double getShelfPrice() {
        return shelfPrice;
    }




}

