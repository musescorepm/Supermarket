import java.util.ArrayList;

public class Supermarket {
    private static int INIT_SHELVES = 3;

    private double rating = 3.;
    private double cleanliness = 100;  // 0-100
    private int popularity = 0;
    private ArrayList<Item> shelves = new ArrayList<>(INIT_SHELVES);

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

    public int countShelves() {
        return shelves.size();
    }

    public Item getItem(int shelveIndex) {
        return shelves.get(shelveIndex);
    }
}
