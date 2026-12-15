import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;

public class Submenu extends JPanel {
    private Runnable close;

    void close() {
        close.run();
    }

    private Submenu() {
        super(new GridBagLayout());
        setOpaque(false);
        setFocusCycleRoot(true);
        addMouseListener(new MouseAdapter() {});
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(new Color(0, 35, 32, 115));
        g.fillRect(0, 0, getWidth(), getHeight());
    }

    // Returns a callback for closing
    static Runnable open(Component parent, String title, Icon icon, JPanel content) {
        return open(parent, title, icon, content, 800, 540);
    }

    static Runnable open(Component parent, String title, Icon icon, JPanel content, int width, int height) {
        JRootPane root = SwingUtilities.getRootPane(parent);
        Component previous = root.getGlassPane();
        if (previous.isVisible()) return () -> {};

        Component focus = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        Submenu submenu = new Submenu();

        // Esc or close button
        Runnable close = () -> {
            submenu.setVisible(false);
            root.setGlassPane(previous);
            if (focus != null)
                focus.requestFocusInWindow();
        };

        submenu.close = close;
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setPreferredSize(new Dimension(width, height));
        panel.setBackground(GameUI.CREAM);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 24, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel heading = GameUI.label(title, 24);
        heading.setIcon(icon);
        header.add(heading, BorderLayout.WEST);
        JButton closeButton = new JButton(new CloseIcon());
        closeButton.setBorder(BorderFactory.createEmptyBorder());
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeButton.addActionListener(event -> close.run());
        closeButton.setPreferredSize(new Dimension(48, 48));
        closeButton.setToolTipText("Close (Esc)");
        closeButton.getAccessibleContext().setAccessibleName("Close");
        header.add(closeButton, BorderLayout.EAST);

        panel.add(header, BorderLayout.NORTH);
        content.setBackground(Color.WHITE);
        panel.add(content, BorderLayout.CENTER);

        submenu.add(panel);
        submenu.registerKeyboardAction(event -> close.run(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), WHEN_IN_FOCUSED_WINDOW);
        root.setGlassPane(submenu);
        submenu.setVisible(true);
        closeButton.requestFocusInWindow();

        return close;
    }

    private static class CloseIcon implements Icon {
        public int getIconWidth() { return 20; }
        public int getIconHeight() { return 20; }

        public void paintIcon(Component component, Graphics g, int x, int y) {
            Graphics2D pen = (Graphics2D) g.create();
            pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            pen.setColor(GameUI.INK);
            pen.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            pen.drawLine(x + 3, y + 3, x + 17, y + 17);
            pen.drawLine(x + 17, y + 3, x + 3, y + 17);
            pen.dispose();
        }
    }
}
