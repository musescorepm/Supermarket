import javax.swing.Timer;

import java.util.random.RandomGenerator;

final class Opening {
    private static final int MAX_CUSTOMERS = 99;
    private static final long MIN_DURATION_MS = 30_000;
    private static final long MAX_DURATION_MS = 90_000;

    private final Supermarket store;
    private final RandomGenerator random;
    private double revenue;
    private int buyers;
    private double satisfaction;
    private int reviewsLeft;
    private int departuresLeft;
    private int nextCustomer;

    public Opening(Supermarket store) {
        this(store, RandomGenerator.getDefault());
    }

    public Opening(Supermarket store, RandomGenerator random) {
        this.store = store;
        this.random = random;
    }

    // Determine the number of customers this run
    public int customerCount() {
        double growth = store.getPopularity() * (0.59 + 0.06 * store.getRating());
        int base = random.nextInt(5, 11) + (int) Math.round(store.getRating() - 3);
        return Math.clamp(base + (int) Math.round(growth), 3, MAX_CUSTOMERS);
    }

    void start(StorePanel view) {
        int count = customerCount();
        long extraTime = (MAX_DURATION_MS - MIN_DURATION_MS) * Math.max(0, count - 7) / (MAX_CUSTOMERS - 7);
        start(view, count, MIN_DURATION_MS + extraTime);
    }

    void start(StorePanel view, int count, long durationMillis) {
        Customer[] customers = new Customer[count];
        for (int i = 0; i < count; i++) {
            customers[i] = new Customer(i + 1, store, random);
        }
        reviewsLeft = random.nextInt(1, Math.min(count, 3) + 1);
        departuresLeft = count;
        view.startOpening(count, durationMillis);

        // Leave time for the last shopper to walk back to the door
        int interval = (int) Math.max(1, (durationMillis - 10000) / Math.max(1, count - 1));
        Timer timer = new Timer(interval, null);
        timer.setInitialDelay(0);
        timer.addActionListener(e -> {
            Customer customer = customers[nextCustomer++];
            if (nextCustomer == count) timer.stop();
            // Exit callback for feedback
            view.addShopper(customer, () -> {
                checkout(customer);
                if (departuresLeft == 0) {
                    double average = satisfaction / count;
                    store.applyFeedback(average);
                    store.nextDay();
                    view.finishOpening(buyers, count, revenue, average);
                }
            });
        });
        timer.start();
    }

    private void checkout(Customer customer) {
        double paid = customer.pay(store);
        if (paid > 0) buyers++;
        revenue += paid;
        if (random.nextInt(departuresLeft) < reviewsLeft) {
            store.getAnnouncements().addMessage(customer.review(store.getDay(), random));
            reviewsLeft--;
        }
        departuresLeft--;
        satisfaction += customer.getSatisfaction();
    }
}
