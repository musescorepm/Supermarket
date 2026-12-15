import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

public class Cheats {
    public Supermarket supermarket;
    private String typed = "";


    public Cheats(Supermarket supermarket) {
        this.supermarket = supermarket;

    }
    private final ArrayList<Item> shelves = new ArrayList<>();

    public void cheatShelves() {
       for (int i = 0; i < supermarket.countShelves(); i++) {
           Item shelf = supermarket.getItem(i);
           Item.Type type = shelf.getType();
           if (type == null) continue;

           int room = supermarket.SHELF_CAPACITY - shelf.getAmount();
           if (room == 0) {
               continue;
           }
           int shortage = room - shelf.getAmount();
           if (shortage > 0) {
               supermarket.addStock(new Item(type, shortage));
           }
           supermarket.fillShelf(i,type,room);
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

    public void check() {
        String msg = null;
        if (typed.endsWith("MONEY")) {
            cheatMoney();
            msg = "Added $1000 to balance";
            typed = "";
        }
        if (typed.endsWith("SHELF")) {
            cheatShelves();
            msg = "Filled every stocked shelf";
            typed = "";
        }
        if (typed.endsWith("STOCK")) {
            cheatStock();
            msg = "Added 20 of everything";
            typed = "";
        }

        if (msg != null) {
            supermarket.getAnnouncements().addMessage(new Message(supermarket.getDay(), "System", "Cheat", "Cheat Activated", msg));
        }

    }

    public void listen() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() == KeyEvent.KEY_TYPED) {
                typed += e.getKeyChar();
                check();
            }
            return false;
        });
    }


}