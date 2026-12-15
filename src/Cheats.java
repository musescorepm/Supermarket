import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

public class Cheats {
    public Supermarket supermarket;
    private String typed = "";


    public Cheats(Supermarket supermarket) {
        this.supermarket = supermarket;
    }

    public void cheatShelves() {
        while (supermarket.countShelves() < Supermarket.MAX_SHELVES)
            supermarket.newShelf();

        int idx = 0;
        var values = Item.Type.values();
        for (int i = 0; i < supermarket.countShelves(); i++) {
           Item shelf = supermarket.getItem(i);
           Item.Type type = shelf.getType();
           if (type == null) {
               type = values[idx];
               idx = (idx + 1) % values.length;
           }

           int room = Supermarket.SHELF_CAPACITY - shelf.getAmount();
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

    public void cheatDay() {
        for (int i = 0; i < 7; i++) {
            supermarket.nextDay();
        }
    }

    public void cheatMoney() {                        // ADDS $1000 TO YOUR BALANCE
        supermarket.addCash(100000);
    }

    public void cheatPopularity() {
        supermarket.setRating(5);
        supermarket.setPopularity(100);
    }

    public void check() {
        String msg = null;
        typed = typed.toUpperCase();
        if (typed.endsWith("MONEY")) {
            cheatMoney();
            msg = "Added $100000 to balance";
            typed = "";
        }
        else if (typed.endsWith("SHELF")) {
            cheatShelves();
            msg = "Filled every stocked shelf";
            typed = "";
        }
        else if (typed.endsWith("STOCK")) {
            cheatStock();
            msg = "Added 20 of everything";
            typed = "";
        }
        else if (typed.endsWith("DAY")) {
            cheatDay();
            msg = "Passed 7 days";
            typed = "";
        }
        else if (typed.endsWith("POPULARITY")) {
            cheatPopularity();
            msg = "Set popularity 100, rating to 5";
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