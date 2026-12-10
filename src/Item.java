public class Item implements Cloneable {
    public enum Type {
        NONE(0.0),
        CUCUMBER(1.99),
        CARROT(1.50),
        TOMATO(2.99),
        POTATO(1.99),
        CABBAGE(3.50),
        PUMPKIN(7.99),
        WHEAT(0.99),
        BEET_ROOT(2.50),
        SUGAR_CANE(2.99),
        APPLE(4.50),
        WATERMELON(9.99),
        ORANGE(4.99),
        STRAWBERRY(4.99),
        BLUEBERRY(5.99);

        private final double marketPrice;

        Type(double marketPrice) {
            this.marketPrice = marketPrice;
        }

        public double getMarketPrice() {
            return marketPrice;
        }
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
