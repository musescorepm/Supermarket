import tool.Console;
import tool.Log;

public class Cheats {
    public Supermarket supermarket;
    String typed = "";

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
            Log.println("Cheat Menu:");
            Log.println("1. Cheat Shelves");
            Log.println("2. Cheat Stock");
            Log.println("3. Cheat Money");
            Log.println("4. Add Shelf");
            Log.println("0. Back");
            Log.println();

            Log.print("Enter your action: ");
            int choice = Console.readChoice();

            switch (choice) {
                case 1:
                    cheatShelves();
                    Log.println("The shelves have been filled.");
                    Console.pass();
                    break;
                case 2:
                    cheatStock();
                    Log.println("Stock has been filled.");
                    Console.pass();
                    break;
                case 3:
                    cheatMoney();
                    Log.println("$1000 has been added to your balance.");
                    Console.pass();
                    break;
                case 4:
                    addShelf();
                    Log.println("A new shelf has been added.");
                    Console.pass();
                    break;
                case 0:
                    return;
                default:
                    Log.println("Invalid choice");
                    Console.pass();
                    break;
            }
        }
    }
}
