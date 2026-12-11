import java.awt.KeyboardFocusManager;
import java.awt.KeyEventDispatcher;
import java.awt.event.KeyEvent;

public class Cheats {

    public Supermarket supermarket;
    String typed = "";

        public Cheats(Supermarket supermarket) {
            this.supermarket = supermarket;
        }

        public void cheatShelves() {            // FILL EVERY SHELF THAT ALREADY HAS AN ITEM TO FULL
        for (int i = 0; i <= supermarket.countShelves(); i++) {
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


}
