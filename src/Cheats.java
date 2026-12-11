public class Cheats {

    public Supermarket supermarket;

    public void cheatShelves() {
        for (int i = 0; i <= supermarket.countShelves(); i++) {
            Item item = supermarket.getItem(i);
            if (!item.isEmpty()) {
                int room = Supermarket.SHELF_CAPACITY - item.getAmount();
                supermarket.fillShelf(i,item.getType(),room);
            }
        }
    }

    public void cheatStock() {
        for (Item.Type type : Item.Type.values()) {
            supermarket.addStock(new Item(type, 20));
        }
    }

}
