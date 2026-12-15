import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

import java.awt.*;

class Walker {
    private static final double SPEED = 0.10;
    private static final double AISLE = 6.5;
    private static final double DOOR = 11;

    Supermarket supermarket;
    final Customer customer;
    final Runnable onExit;  // Add feedback
    double x = DOOR;
    double y = 10.5;
    Art.Direction direction = Art.Direction.UP;
    int frame;
    int pause;
    int target;
    double shelfX;
    double shelfY;
    boolean crossing;

    Walker(Supermarket supermarket, Customer customer, Runnable onExit) {
        this.supermarket = supermarket;
        this.customer = customer;
        this.onExit = onExit;

        // Browse an existing shelf even when everything on the list is sold out
        int first = customer.nextShelf(supermarket);
        move(first < 0 ? 0 : first);
    }

    void move(int index) {
        target = index;
        if (index < 0) {
            shelfX = DOOR;
            shelfY = 11.2;
        } else {
            Rectangle slot = ShelfRenderer.getSlotBounds(index);
            double center = (slot.getCenterX() - 25) / 81;
            shelfX = center + (center < DOOR ? 1.25 : -1.25);
            shelfY = (slot.getCenterY() - 38) / 83 + 0.4;
        }
        crossing = x != shelfX;
    }

    // Change aisles below the racks, then walk alongside the target shelf
    boolean step() {
        if (pause > 0) {
            pause--;
            return false;
        }
        if (crossing) {
            if (!walk(x, AISLE)) return false;
            if (!walk(shelfX, AISLE)) return false;
            // End crossing
            crossing = false;
        }
        if (!walk(shelfX, shelfY)) return false;
        if (target < 0) return true;

        direction = x < DOOR ? Art.Direction.LEFT : Art.Direction.RIGHT;
        customer.shopAt(supermarket, target);
        // Pause 16 frames to shop
        pause = 16;
        move(customer.nextShelf(supermarket));
        return false;
    }

    boolean walk(double toX, double toY) {
        if (x == toX && y == toY) return true;
        if (x != toX) {
            direction = x < toX ? Art.Direction.RIGHT : Art.Direction.LEFT;
            x = Math.abs(toX - x) <= SPEED ? toX : x + Math.copySign(SPEED, toX - x);
        } else {
            direction = y < toY ? Art.Direction.DOWN : Art.Direction.UP;
            y = Math.abs(toY - y) <= SPEED ? toY : y + Math.copySign(SPEED, toY - y);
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
            drawSprite(scene, sprite, shopper.x, shopper.y);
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




