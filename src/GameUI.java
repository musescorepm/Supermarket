import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

public class GameUI {
    static final Color INK = new Color(0x073F39);
    static final Color CREAM = new Color(0xFFF9E6);
    static final Color GREEN = new Color(0x98E451);
    static final Color DEBT = new Color(0xB52E28);
    static final Color MUTED = new Color(0x50726E);
    static final Color ACCENT = new Color(0x08786B);
    static final Color SELECTED = new Color(0xDDF5DA);
    static final Color DISABLED = new Color(0xDDE5E2);

    private GameUI() {}

    static void animate(JPanel panel, ActionListener step) {
        new Timer(30, step).start();
    }

    static JPanel exterior(Art art, JPanel panel) {
        return exterior(art.exterior, panel);
    }

    static JPanel exterior(BufferedImage image, JPanel panel) {
        for (Component child : panel.getComponents()) {
            JComponent component = (JComponent) child;
            component.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        JPanel scene = background(image);
        scene.setLayout(new GridBagLayout());
        GridBagConstraints position = new GridBagConstraints();
        position.weightx = 1;
        position.anchor = GridBagConstraints.WEST;
        position.insets = new Insets(0, 42, 0, 0);
        scene.add(panel, position);
        return scene;
    }

    static Font font(int size) {
        return new Font("Segoe UI", Font.BOLD, size);
    }

    static JLabel label(String text, int size) {
        JLabel label = new JLabel(text);
        label.setFont(font(size));
        label.setForeground(INK);
        return label;
    }

    static JPanel background(BufferedImage image) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D graphics = (Graphics2D) g.create();
                graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                graphics.drawImage(image, 0, 0, getWidth(), getHeight(), null);
                graphics.dispose();
            }
        };
    }

    static JPanel card() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                paintBox(g, getWidth(), getHeight(), CREAM, 30);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));
        return card;
    }

    static JButton button(String title, Icon icon, boolean primary, Runnable action) {
        Music click = new Music("Click.wav");
        JButton button = new JButton(title, icon) {
            @Override protected void paintComponent(Graphics g) {
                Color fill = primary || isSelected() ? GREEN : Color.WHITE;
                if (!isEnabled())
                    fill = DISABLED;  // Add disabled
                else if (getModel().isPressed())
                    fill = fill.darker();
                else if (getModel().isRollover() || isFocusOwner())
                    fill = new Color(0xC5F5BE);
                paintBox(g, getWidth(), getHeight(), fill, 22);
                super.paintComponent(g);
            }
        };
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(7, 12, 9, 12));
        button.setForeground(INK);
        button.setFont(font(18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(_ -> {
            click.start();
            action.run();
        });
        // Hand cursor when enabled
        button.addPropertyChangeListener("enabled", e -> {
            button.setCursor(Cursor.getPredefinedCursor(
                    button.isEnabled() ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR
            ));
        });
        return button;
    }

    public static JTextArea textArea(Font font) {
        JTextArea text = new JTextArea();
        text.setFont(font);
        text.setForeground(GameUI.INK);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setOpaque(false);
        text.setAlignmentX(Component.LEFT_ALIGNMENT);
        return text;
    }

    private static void paintBox(Graphics g, int width, int height, Color fill, int radius) {
        Graphics2D graphics = (Graphics2D) g.create();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setColor(fill);
        graphics.fillRoundRect(1, 1, width - 3, height - 3, radius, radius);
        graphics.setStroke(new BasicStroke(2));
        graphics.setColor(INK);
        graphics.drawRoundRect(1, 1, width - 3, height - 3, radius, radius);
        graphics.dispose();
    }
}
