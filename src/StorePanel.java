import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class StorePanel extends JPanel {
    private final Supermarket supermarket;
    private final JLabel day = GameUI.label("", 21);
    private final JLabel stars = GameUI.label("", 26);
    private final JLabel popularity = GameUI.label("", 16);
    private final JLabel cash = GameUI.label("", 21);
    private final JLabel storeName = GameUI.label("", 25);
    private final Shopper floor;
    private final EmployeeUI floor2;

    public StorePanel(Art art, Supermarket supermarket, Game game) {
        super(new BorderLayout());
        this.supermarket = supermarket;
        setBackground(GameUI.CREAM);
        add(statusBar(art), BorderLayout.NORTH);
        floor = new Shopper(art,supermarket);
        floor2 = new EmployeeUI(art,supermarket);
        JPanel layers = new JPanel() {
            @Override
            public boolean isOptimizedDrawingEnabled() {
                return false;
            }
        };
        layers.setLayout(new OverlayLayout(layers));
        layers.add(floor2);   // This only draws the employees
        layers.add(floor);    // This draws the customers, backgrounds
        add(layers, BorderLayout.CENTER);
        supermarket.onShelvesChanged(floor::repaint);
        add(controlBar(art, game), BorderLayout.SOUTH);
        supermarket.onStatusChanged(this::refreshStatus);
        refreshStatus();
    }

    private JPanel storeFloor(Art art) {
        BufferedImage shopper = art.customer(Art.Direction.UP, Art.Pose.IDLE);
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D scene = (Graphics2D) g.create();
                scene.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                scene.drawImage(art.interior, 0, 0, getWidth(), getHeight(), null);
                ShelfRenderer.draw(scene, art, supermarket, getWidth(), getHeight());
                drawSprite(scene, shopper, 11, 8.5);  // DEMO
                scene.dispose();
            }

            // DEMO
            // The 22 x 8 floor starts at (25, 38)
            // (col, row) start at top-left corner
            // Use code like this to render the customer
            // Locate the sprites at their feet
            private void drawSprite(Graphics2D scene, BufferedImage sprite, double column, double row) {
                double sx = (double) getWidth() / art.interior.getWidth();
                double sy = (double) getHeight() / art.interior.getHeight();
                int x = (int) Math.round((25 + column * 81) * sx);
                int y = (int) Math.round((38 + row * 83) * sy);
                int height = (int) Math.round(100 * Math.min(sx, sy));
                int width = height * sprite.getWidth() / sprite.getHeight();
                scene.drawImage(sprite, x - width / 2, y - height, width, height, null);
            }
        };
    }

    // Call after every status change
    private void refreshStatus() {
        storeName.setText(supermarket.getName());
        day.setText("Day " + supermarket.getDay());

        double rating = supermarket.getRating();
        int filled = Math.clamp(Math.round(rating), 0, 5);
        stars.setText("★".repeat(filled) + "☆".repeat(5 - filled));
        popularity.setText("Popularity " + supermarket.getPopularity() + "/100");

        double balance = supermarket.getBalance();
        cash.setText((balance < 0 ? "-$" : "$") + "%,.2f".formatted(Math.abs(balance)));
        cash.setForeground(balance < 0 ? GameUI.DEBT : GameUI.INK);
    }

    private JPanel statusBar(Art art) {
        JPanel status = new JPanel(new BorderLayout());
        status.setOpaque(false);
        status.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        left.setOpaque(false);
        left.add(day);

        stars.setFont(new Font(Font.DIALOG, Font.BOLD, 26));
        stars.setForeground(new Color(0xCC8300));
        left.add(stars);
        status.add(left, BorderLayout.WEST);

        storeName.setIcon(art.leaf);
        storeName.setHorizontalAlignment(SwingConstants.CENTER);
        status.add(storeName, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 10));
        right.setOpaque(false);
        right.add(popularity);
        right.add(cash);
        status.add(right, BorderLayout.EAST);

        return status;
    }

    private JPanel controlBar(Art art, Game game) {
        JPanel controls = new JPanel(new GridLayout(1, 5, 14, 0));
        controls.setOpaque(false);
        controls.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        // TODO: Add a new icon for inventory
        controls.add(GameUI.button("Inventory", art.leaf, false, game::showInventory));
        controls.add(GameUI.button("Messages", art.messages, false, game::showMessages));
        controls.add(GameUI.button("Finance", art.finance, false, game::showFinance));
        controls.add(GameUI.button("Hiring", art.hiring, false, game::showHiring));
        controls.add(GameUI.button("Open Supermarket", null, true, game::openSupermarket));
        return controls;
    }

    public void addShopper() {
        floor.addShopper();
    }
}

