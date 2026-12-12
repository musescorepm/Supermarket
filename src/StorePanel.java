import javax.swing.*;
import java.awt.*;

public class StorePanel extends JPanel {
    private final Supermarket supermarket;
    private final JLabel day = GameUI.label("", 21);
    private final JLabel stars = GameUI.label("", 26);
    private final JLabel popularity = GameUI.label("", 16);
    private final JLabel cash = GameUI.label("", 21);
    private final JLabel storeName = GameUI.label("", 25);

    public StorePanel(Art art, Supermarket supermarket, Game game) {
        super(new BorderLayout());
        this.supermarket = supermarket;
        setBackground(GameUI.CREAM);
        add(statusBar(art), BorderLayout.NORTH);
        add(GameUI.background(art.interior), BorderLayout.CENTER);
        add(controlBar(art, game), BorderLayout.SOUTH);
        supermarket.onStatusChanged(this::refreshStatus);
        refreshStatus();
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
        JPanel controls = new JPanel(new GridLayout(1, 4, 14, 0));
        controls.setOpaque(false);
        controls.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        controls.add(GameUI.button("Messages", art.messages, false, game::showMessages));
        controls.add(GameUI.button("Finance", art.finance, false, game::showFinance));
        controls.add(GameUI.button("Hiring", art.hiring, false, game::showHiring));
        controls.add(GameUI.button("Open Supermarket", null, true, game::openSupermarket));
        return controls;
    }
}

