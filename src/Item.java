public class Item implements Cloneable {
    public enum Type {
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
        BLUEBERRY(5.99),
        LEMON(1.49),
        PEAR(3.99);

        private final double marketPrice;

        Type(double marketPrice) {
            this.marketPrice = marketPrice;
        }

        public double getMarketPrice() {
            return marketPrice;
        }

        @Override
        public String toString() {
            return switch (this) {
                case CUCUMBER -> "Cucumber";
                case CARROT -> "Carrot";
                case TOMATO -> "Tomato";
                case POTATO -> "Potato";
                case CABBAGE -> "Cabbage";
                case PUMPKIN -> "Pumpkin";
                case WHEAT -> "Wheat";
                case BEET_ROOT -> "Beetroot";
                case SUGAR_CANE -> "Sugar Cane";
                case APPLE -> "Apple";
                case WATERMELON -> "Watermelon";
                case ORANGE -> "Orange";
                case STRAWBERRY -> "Strawberry";
                case BLUEBERRY -> "Blueberry";
                case LEMON -> "Lemon";
                case PEAR -> "Pear";
            };
        }
    }

    private final Type type;
    private int amount;

    Item() {
        this(null, 0);
    }

    Item(Type type) {
        this(type, 0);
    }

    Item(Type type, int amount) {
        this.type = type;
        setAmount(amount);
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
        if (amount < 0 || (amount > 0 && type == null)) {
            throw new IllegalArgumentException();
        }
        this.amount = amount;
    }

    public int changeAmount(int d) {
        setAmount(amount + d);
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
