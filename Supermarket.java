public class Supermarket {

        private String name;
        private double deposit;
        private double rating;
        private int cleanliness;

        private double sellPrice;
        private double buyPrice;
        private int stock;
        private int timesBought;
        private boolean isPopular;
        private double marketPrice;


        public Supermarket(String name, double deposit, double rating, int cleanliness) {
            this.name = name;
            this.deposit = deposit;
            this.rating = rating;
            this.cleanliness = cleanliness;
        }


    public void setPrice(double p) {                  // Set the price for items
        if (p > 0.0) {
            sellPrice = p;
        } else {
            System.out.println("Price can't be negative or free");
        }
    }
    public boolean isPopular() {
        return timesBought >= 30;
    }
    public int getStock() {
        return stock;
    }
    public double getSellPrice() {
        return sellPrice;
    }
    public double getDeposit() {
        return deposit;
    }
    public void setRatings(int r) {
        if (r >= 1 && r <= 5) {
            rating = r;
        }

    }
    public double sell(int quantity) {                 // When customer purchases items, this gets called
        if (quantity <= stock) {
            stock -= quantity;
            timesBought += quantity;
        } else {
            timesBought = stock;
            stock = 0;
        }
        return quantity * sellPrice;
    }
    public void purchaseItems(int amount) {                // Buy stuff from farm
        if (deposit <= amount * buyPrice) {
            stock += amount;
        } else {
            System.out.println("You don't have enough money");
        }

    }
    public double demand() {
        double ratio = sellPrice / marketPrice;

        if (ratio <= 1) {
            return 10.0;
        }
        return 10.0 - (ratio * 4);
    }

}