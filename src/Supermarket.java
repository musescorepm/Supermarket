public class Supermarket {
    private double rating = 3.;
    private double cleanliness = 100;  // 0-100
    private int popularity = 0;

    public Supermarket() {}

    public Supermarket(String name, double rating, int cleanliness) {
        this.rating = rating;
        this.cleanliness = cleanliness;
    }

    public double getRating() {
        return rating;
    }

    public double getCleanliness() {
        return cleanliness;
    }

    public int getPopularity() {
        return popularity;
    }
}
