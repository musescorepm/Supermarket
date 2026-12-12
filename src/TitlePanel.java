import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class TitlePanel extends JPanel {
    private final JTextField name = new JTextField();

    public TitlePanel(Art art, Consumer<String> startGame) {
        super(new BorderLayout());
        JPanel panel = GameUI.card();
        JLabel error = GameUI.label(" ", 14);
        error.setForeground(GameUI.DEBT);

        name.setFont(GameUI.font(20));
        name.setPreferredSize(new Dimension(300, 42));
        JButton start = GameUI.button("Start", art.leaf, true, () -> {
            String value = name.getText().trim();
            if (!value.matches("[A-Za-z][A-Za-z0-9_]{2,9}")) {
                error.setText("3–10 letters, digits or _. Start with a letter.");
                return;
            }
            startGame.accept(value);
        });
        name.addActionListener(event -> start.doClick());

        panel.add(GameUI.label("Supermarket", 38));
        panel.add(Box.createVerticalStrut(22));
        panel.add(GameUI.label("Name your store:", 17));
        panel.add(Box.createVerticalStrut(6));
        panel.add(name);
        panel.add(error);
        panel.add(Box.createVerticalStrut(8));
        panel.add(start);
        add(GameUI.exterior(art, panel));
    }

    public void focusName() {
        name.requestFocusInWindow();
    }
}
