import javax.swing.*;
import java.awt.*;

public class StorePanel extends JPanel {
    private final Supermarket supermarket;
    private final JLabel day = GameUI.label("", 21);
    private final JLabel stars = new JLabel("☆☆☆☆☆") {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            double rating = supermarket.getRating();
            // Only draw portion of the stars when the rating is not whole
            Graphics fill = g.create();
            fill.clipRect(0, 0, (int) Math.round(getWidth() * rating / 5), getHeight());
            fill.setColor(getForeground());
            fill.drawString("★★★★★", 0, getBaseline(getWidth(), getHeight()));
            fill.dispose();
        }
    };
    private final JLabel popularity = GameUI.label("", 16);
    private final JLabel cash = GameUI.label("", 21);
    private final JLabel storeName = GameUI.label("", 25);
    private final JLabel openingStatus = GameUI.label(" ", 16);
    private final JPanel controls = new JPanel(new GridLayout(1, 5, 14, 0));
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

    // Call after every status change
    private void refreshStatus() {
        storeName.setText(supermarket.getName());
        day.setText("Day " + supermarket.getDay());

        stars.repaint();
        popularity.setText("Popularity " + supermarket.getPopularity() + "/100");

        double balance = supermarket.getBalance();
        cash.setText((balance < 0 ? "-$" : "$") + "%,.2f".formatted(Math.abs(balance)));
        cash.setForeground(balance < 0 ? GameUI.DEBT : GameUI.INK);

        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);

        if (supermarket.getBalance() < -100000) {
            JPanel glass = (JPanel) frame.getGlassPane();
            glass.removeAll();
            glass.setLayout(new GridBagLayout());
            glass.setOpaque(false);

            ImageIcon rawIcon = new ImageIcon("art/lose.png");
            Image scaledImg = rawIcon.getImage().getScaledInstance(1280, 800, Image.SCALE_SMOOTH);
            JLabel lose = new JLabel(new ImageIcon(scaledImg));
            glass.add(lose);

            glass.setVisible(true);
            glass.requestFocusInWindow();
            glass.revalidate();
            glass.repaint();

            JOptionPane.showMessageDialog(frame, "You lose!");
        } else if (supermarket.getRating() == 5) {
            JOptionPane.showMessageDialog(frame, "You Win!");
        }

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
        controls.setOpaque(false);
        controls.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        controls.add(GameUI.button("Inventory", art.leaf, false, game::showInventory));
        controls.add(GameUI.button("Messages", art.messages, false, game::showMessages));
        controls.add(GameUI.button("Finance", art.finance, false, game::showFinance));
        controls.add(GameUI.button("Hiring", art.hiring, false, game::showHiring));
        controls.add(GameUI.button("Open Supermarket", null, true, game::openSupermarket));
        openingStatus.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(openingStatus, BorderLayout.NORTH);
        footer.add(controls, BorderLayout.CENTER);
        return footer;
    }

    boolean isOpening() {
        return !floor.isEnabled();
    }

    void startOpening(int count, long durationMillis) {
        setActionsEnabled(false);
        openingStatus.setText("Open for %d customers · About %d seconds".formatted(count, durationMillis / 1000));
    }

    void finishOpening(int buyers, int count, double revenue, double satisfaction) {
        openingStatus.setText("Closed · %d/%d customers bought items · Sales $%,.2f · Satisfaction %.1f/100".formatted(buyers, count, revenue, satisfaction));
        refreshStatus();
        setActionsEnabled(true);
    }

    private void setActionsEnabled(boolean enabled) {
        for (Component button : controls.getComponents()) {
            button.setEnabled(enabled);
        }
        floor.setEnabled(enabled);
    }

    void addShopper(Customer customer, Runnable onExit) {
        floor.addShopper(customer, onExit);
    }
}

