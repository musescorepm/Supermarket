import java.util.ArrayList;

public class Customer {
    private String name;
    private double budget;  // How much money they plan to spent
    private ArrayList<Item> plan;
    private double satisfaction;  // 0-100

    public Customer(String name, double budget) {
        this.name = name;
        this.budget = budget;
        this.plan = new ArrayList<>();
        this.satisfaction = 100.;
    }

    public Customer(String name, double budget, ArrayList<Item> plan, double satisfaction) {
        this(name, budget);
        this.plan = new ArrayList<>(plan);
        this.satisfaction = satisfaction;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void enterSupermarket() {
        System.out.println(name + " entered src.Supermarket");
    }

    public void makeComment() {
        // This can be added to message system
        // This effects the rating
    }

    public void pay() {

    }

    public void exitSupermarket() {
        System.out.println(name + " left src.Supermarket");
    }
}
