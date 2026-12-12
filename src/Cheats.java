import tool.Console;
import tool.Log;

public class Cheats {
    public Supermarket supermarket;

    public Cheats(Supermarket supermarket) {
        this.supermarket = supermarket;
    }

    public void cheatShelves() {
        for (int i = 0; i < supermarket.countShelves(); i++) {
            Item shelf = supermarket.getItem(i);
            int room = Supermarket.SHELF_CAPACITY - shelf.getAmount();
            if (room == 0) continue;

            Item.Type type = shelf.getType();
            if (shelf.isEmpty()) {
                Log.println(Log.CYAN, "Choose a product for empty shelf " + (i + 1) + ".");
                type = supermarket.chooseProduct();
                if (type == null) continue;
            }

            int shortage = room - supermarket.getStock(type);
            if (shortage > 0) addStock(type, shortage);
            if (supermarket.fillShelf(i, type, room)) {
                Log.success("Shelf " + (i + 1) + " filled with " + type + ".");
            }
        }
    }

    private void addStock(Item.Type type, int quantity) {
        supermarket.addStock(new Item(type, quantity));
    }

    public void cheatStock() {
        for (Item.Type type : Item.Type.values()) {
            addStock(type, 20);
        }
    }

    public void cheatMoney() {                        // ADDS $1000 TO YOUR BALANCE
        supermarket.addCash(1000);
    }

    public void addShelf() {
        if (supermarket.newShelf()) {
            Log.success("A new shelf has been added.");
        } else {
            Log.error("Shelf limit reached (" + Supermarket.MAX_SHELVES + ").");
        }
    }

    public void openMenu() {
        while (true) {
            Log.clear();
            Log.heading("Cheat Menu");
            Log.option(1, "Cheat Shelves");
            Log.option(2, "Cheat Stock");
            Log.option(3, "Cheat Money");
            Log.option(4, "Add Shelf (%d/%d)".formatted(supermarket.countShelves(), Supermarket.MAX_SHELVES));
            Log.option(0, "Back");
            Log.println();

            Log.prompt("Enter your action: ");
            int choice = Console.readChoice();

            switch (choice) {
                case 1:
                    cheatShelves();
                    Console.pass();
                    break;
                case 2:
                    cheatStock();
                    Log.success("Stock has been filled.");
                    Console.pass();
                    break;
                case 3:
                    cheatMoney();
                    Log.success("$1000 has been added to your balance.");
                    Console.pass();
                    break;
                case 4:
                    addShelf();
                    Console.pass();
                    break;
                case 0:
                    return;
                default:
                    Log.error("Invalid choice");
                    Console.pass();
                    break;
            }
        }
    }
}