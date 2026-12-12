import tool.Console;
import tool.Log;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.random.RandomGenerator;

final class Opening {
    private static final int MAX_CUSTOMERS = 99;
    private static final long MIN_DURATION_MS = 30_000;
    private static final long MAX_DURATION_MS = 90_000;

    private enum Action { ENTER, SHOP, PAY, LEAVE }
    private record Event(double time, Customer customer, Action action) {}

    private final Supermarket store;
    private final RandomGenerator random;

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

    // Pre-determine the events so they happen in order
    private List<Event> schedule(int count) {
        List<Event> events = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Customer customer = new Customer(i + 1, store, random);
            double arrival = (i + random.nextDouble()) / count;
            double shopping = arrival + random.nextDouble(0.04, 0.18);
            double payment = shopping + random.nextDouble(0.03, 0.12);
            events.add(new Event(arrival, customer, Action.ENTER));
            events.add(new Event(shopping, customer, Action.SHOP));
            events.add(new Event(payment, customer, Action.PAY));
            events.add(new Event(payment + random.nextDouble(0.01, 0.06), customer, Action.LEAVE));
        }
        events.sort(Comparator.comparingDouble(Event::time));
        return events;
    }

    void run() {
        int count = customerCount();
        long extraTime = (MAX_DURATION_MS - MIN_DURATION_MS) * Math.max(0, count - 7) / (MAX_CUSTOMERS - 7);
        run(count, MIN_DURATION_MS + extraTime);
        Console.pass();
    }

    void run(int count, long durationMillis) {
        List<Event> events = schedule(count);
        double start = events.getFirst().time();
        double span = events.getLast().time() - start;
        Log.println(Log.LIGHT_PURPLE, "Day %d: Open for %d customers (about %d seconds).".formatted(
                store.getDay(), count, durationMillis / 1000));

        long started = System.nanoTime();
        double revenue = 0;
        int buyers = 0;
        double satisfaction = 0;
        int reviewsLeft = random.nextInt(1, Math.min(count, 3) + 1);
        int departuresLeft = count;
        for (Event event : events) {
            long target = Math.round(durationMillis * (event.time() - start) / span);
            long wait = target - (System.nanoTime() - started) / 1_000_000;
            if (wait > 0) {
                try {
                    Thread.sleep(wait);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
            }

            Customer customer = event.customer();
            switch (event.action()) {
                case ENTER -> customer.enter();
                case SHOP -> customer.shop(store);
                case PAY -> {
                    double paid = customer.pay(store);
                    if (paid > 0) buyers++;
                    revenue += paid;
                }
                case LEAVE -> {
                    customer.leave();
                    if (random.nextInt(departuresLeft) < reviewsLeft) {
                        store.getAnnouncements().addMessage(customer.review(store.getDay(), random));
                        reviewsLeft--;
                    }
                    departuresLeft--;
                    satisfaction += customer.getSatisfaction();
                }
            }
        }

        double average = satisfaction / count;
        store.applyFeedback(average);
        store.nextDay();
        Log.println();
        Log.println("%s %d/%d bought items | Sales %s | Satisfaction %s".formatted(
                Log.color(Log.LIGHT_PURPLE, "Closed:"), buyers, count,
                Log.color(Log.LIGHT_GREEN, "$%.2f".formatted(revenue)),
                Log.satisfaction(average, "%.1f/100".formatted(average))));
        Log.println("Rating %s | Popularity %s | %s".formatted(
                Log.color(Log.LIGHT_YELLOW, "%.2f/5".formatted(store.getRating())),
                Log.color(Log.CYAN, store.getPopularity() + "/100"),
                Log.color(Log.LIGHT_PURPLE, "Day %d begins.".formatted(store.getDay()))));
    }
}
