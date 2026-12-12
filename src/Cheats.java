import tool.Console;
import tool.Log;

public class Cheats {
    public Supermarket supermarket;

    public Cheats(Supermarket supermarket) {
        this.supermarket = supermarket;
    }

    public void cheatShelves() {            // FILL EVERY SHELF THAT ALREADY HAS AN ITEM TO FULL
        for (int i = 0; i < supermarket.countShelves(); i++) {
            Item item = supermarket.getItem(i);
            if (!item.isEmpty()) {
                int room = Supermarket.SHELF_CAPACITY - item.getAmount();
                supermarket.fillShelf(i,item.getType(),room);
            }
        }
    }

    public void cheatStock() {                         // ADD 20 OF EVERY ITEM TO THE BACKROOM STOCK
        for (Item.Type type : Item.Type.values()) {
            supermarket.addStock(new Item(type, 20));
        }
    }

    public void cheatMoney() {                        // ADDS $1000 TO YOUR BALANCE
            supermarket.setBalance(supermarket.getBalance() + 1000);
    }

    public void addShelf() {
            supermarket.newShelf();
    }

    public void openMenu() {
        while (true) {
            Log.clear();
            Log.println(Log.PURPLE, "=== Cheat Menu ===");
            Log.println(Log.LIGHT_PURPLE, "1. Cheat Shelves");
            Log.println(Log.LIGHT_PURPLE, "2. Cheat Stock");
            Log.println(Log.LIGHT_YELLOW, "3. Cheat Money");
            Log.println(Log.LIGHT_PURPLE, "4. Add Shelf");
            Log.println(Log.LIGHT_GRAY, "0. Back");
            Log.println();

            Log.print(Log.PURPLE, "Enter your action: ");
            int choice = Console.readChoice();

            switch (choice) {
                case 1:
                    cheatShelves();
                    Log.println(Log.LIGHT_GREEN, "The shelves have been filled.");
                    Console.pass();
                    break;
                case 2:
                    cheatStock();
                    Log.println(Log.LIGHT_GREEN, "Stock has been filled.");
                    Console.pass();
                    break;
                case 3:
                    cheatMoney();
                    Log.println(Log.LIGHT_YELLOW, "$1000 has been added to your balance.");
                    Console.pass();
                    break;
                case 4:
                    addShelf();
                    Log.println(Log.LIGHT_GREEN, "A new shelf has been added.");
                    Console.pass();
                    break;
                case 0:
                    return;
                default:
                    Log.println(Log.LIGHT_RED, "Invalid choice");
                    Console.pass();
                    break;
            }
        }
    }
}