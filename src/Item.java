public class Item implements Cloneable {
    public enum Type {
        NONE,
        CUCUMBER,
        CARROT,
        // TODO: Add more
    }

    private Type type;
    private int amount;

    Item() {
        this.type = Type.NONE;
        this.amount = 0;
    }

    Item(Type type) {
        this.type = type;
        this.amount = 0;
    }

    Item(Type type, int amount) {
        this.type = type;
        this.amount = amount;
    }

    public boolean isEmpty() {
        return this.amount == 0;
    }

    public Type getType() {
        return type;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public int changeAmount(int d) {
        amount += d;
        assert amount >= 0;
        return amount;
    }

    public boolean sameType(Item item) {
        return this.type == item.getType();
    }

    @Override
    public Item clone() {
        try {
            return (Item) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
