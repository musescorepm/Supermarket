public class Item implements Cloneable {
    public enum Type {
        CUCUMBER,
        CARROT,
        // TODO: Add more
    }

    private Type type;
    private int amount;

    Item(Type type, int amount) {
        this.type = type;
        this.amount = amount;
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

    @Override
    public Item clone() {
        try {
            return (Item) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
