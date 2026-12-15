import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import javax.swing.*;

class Walker {
    private static final double TOP = 0.9;
    private static final double BOTTOM = 6.5;
    private static final double DOOR = 11;
    private final double speed = ThreadLocalRandom.current().nextDouble(0.09, 0.115);

    Supermarket supermarket;
    final Customer customer;
    final Runnable onExit;  // Add feedback
    double x = DOOR;
    double y = 10.5;
    // Small first to prevent stacking
    final double shiftX = ThreadLocalRandom.current().nextDouble(-0.32, 0.32);
    final double shiftY = ThreadLocalRandom.current().nextDouble(-0.18, 0.18);
    Art.Direction direction = Art.Direction.UP;
    int frame;
    int pause;
    int target;
    double shelfX;
    double shelfY;
    double aisle;
    boolean fromLeft;
    boolean browsing;
    boolean crossing;

    Walker(Supermarket supermarket, Customer customer, Runnable onExit) {
        this.supermarket = supermarket;
        this.customer = customer;
        this.onExit = onExit;

        // Sometimes go to another shelf before shopping
        int first = customer.nextShelf(supermarket);
        int browse = ThreadLocalRandom.current().nextInt(supermarket.countShelves());
        browsing = first < 0 || (browse != first && ThreadLocalRandom.current().nextDouble() < 0.2);
        move(browsing ? browse : first);
    }

    void move(int index) {
        target = index;
        if (index < 0) {
            aisle = BOTTOM;
            shelfX = DOOR;
            shelfY = 11.2;
        } else {
            Rectangle slot = ShelfRenderer.getSlotBounds(index);
            double center = (slot.getCenterX() - 25) / 81;
            // Stay on the same side for another item on this rack
            if (Math.abs(x - center) > 1.3) fromLeft = ThreadLocalRandom.current().nextBoolean();
            // Random top or bottom
            aisle = ThreadLocalRandom.current().nextDouble() < 0.3 ? TOP : BOTTOM;
            shelfX = center + (fromLeft ? -1.25 : 1.25);
            shelfY = (slot.getCenterY() - 38) / 83 + 0.4;
        }
        crossing = x != shelfX;
    }

    // Cross above or below the racks, then walk alongside the target shelf
    boolean step() {
        if (pause > 0) {
            pause--;
            return false;
        }
        if (crossing) {
            if (!walk(x, aisle)) return false;
            if (!walk(shelfX, aisle)) return false;
            // End crossing
            crossing = false;
        }
        if (!walk(shelfX, shelfY)) return false;
        if (target < 0) return true;

        direction = fromLeft ? Art.Direction.RIGHT : Art.Direction.LEFT;
        // A browse can record missing items but never takes stock
        customer.shopAt(supermarket, browsing ? -1 : target);
        browsing = false;
        pause = ThreadLocalRandom.current().nextInt(12, 27);
        move(customer.nextShelf(supermarket));
        return false;
    }

    boolean walk(double toX, double toY) {
        if (x == toX && y == toY) return true;
        if (x != toX) {
            direction = x < toX ? Art.Direction.RIGHT : Art.Direction.LEFT;
            x = Math.abs(toX - x) <= speed ? toX : x + Math.copySign(speed, toX - x);
        } else {
            direction = y < toY ? Art.Direction.DOWN : Art.Direction.UP;
            y = Math.abs(toY - y) <= speed ? toY : y + Math.copySign(speed, toY - y);
        }
        frame++;
        return false;
    }
}


public class Shopper extends JPanel {
    private static final Art.Pose[] CYCLE = {Art.Pose.STEP_A, Art.Pose.IDLE, Art.Pose.STEP_B, Art.Pose.IDLE};
    private static final Art.Pose[] CYCLE_CARRY = {Art.Pose.CARRY_STEP_A, Art.Pose.CARRY_IDLE, Art.Pose.CARRY_STEP_B, Art.Pose.CARRY_IDLE};

    private final Art art;
    private final Supermarket supermarket;
    private final Map<Customer, Walker> shoppers = new LinkedHashMap<>();
    private final ShelfUI shelf;

    public Shopper(Art art, Supermarket supermarket) {
        this.art = art;
        this.supermarket = supermarket;
        this.shelf = new ShelfUI(supermarket, art);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });

        new Timer(30, e -> {
            if (shoppers.isEmpty()) return;
            var walkers = shoppers.values().iterator();
            while (walkers.hasNext()) {
                Walker walker = walkers.next();
                if (walker.step()) {
                    walkers.remove();
                    walker.onExit.run();
                }
            }
            repaint();
        }).start();
    }

    public void addShopper(Customer customer, Runnable onExit) {
        shoppers.put(customer, new Walker(supermarket, customer, onExit));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D scene = (Graphics2D) g;
        scene.drawImage(art.interior, 0,0,getWidth(), getHeight(), null);
        ShelfRenderer.draw(scene,art,supermarket,getWidth(),getHeight());

        for (Walker shopper : shoppers.values()) {
            Art.Pose[] cycle = shopper.customer.carrying() ? CYCLE_CARRY : CYCLE;
            int pose = shopper.pause > 0 ? 1 : shopper.frame / 6 % 4;
            BufferedImage sprite = art.customer(shopper.direction, cycle[pose]);
            drawSprite(scene, sprite, shopper.x + shopper.shiftX, shopper.y + shopper.shiftY);
        }
    }

    private void drawSprite(Graphics2D scene, BufferedImage sprite, double column, double row) {
        double sx = (double) getWidth() / art.interior.getWidth();
        double sy = (double) getHeight() / art.interior.getHeight();
        int x = (int) Math.round((25 + column * 81) * sx);
        int y = (int) Math.round((38 + row * 83) * sy);
        int height = (int) Math.round(100 * Math.min(sx, sy));
        int width = height * sprite.getWidth() / sprite.getHeight();
        scene.drawImage(sprite, x - width / 2, y - height, width, height, null);
    }

    private void handleMouseClick(int x, int y) {
        if (!isEnabled()) return;
        double imgX = (double) x * art.interior.getWidth() / getWidth();
        double imgY = (double) y * art.interior.getHeight() / getHeight();

        int n = supermarket.countShelves();
        int clickable = Math.min(n + 1, Supermarket.MAX_SHELVES);
        for (int i = 0; i < clickable; i++) {
            Rectangle bound = ShelfRenderer.getSlotBounds(i);
            if (bound.contains(imgX, imgY)) {
                shelf.open(this, art, i);
                return;
            }
        }
    }
}




