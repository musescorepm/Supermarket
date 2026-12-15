import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

class EndingPanel extends JPanel {
    EndingPanel(BufferedImage image, String title, String first, String last,
                String choice, Runnable action, Runnable close) {
        super(new BorderLayout());

        JPanel panel = GameUI.card();
        panel.add(GameUI.label(title, 28));
        panel.add(Box.createVerticalStrut(16));
        JLabel dialogue = GameUI.label(storyText(first), 20);
        panel.add(dialogue);
        panel.add(Box.createVerticalStrut(24));

        CardLayout pages = new CardLayout();
        JPanel actions = new JPanel(pages);
        actions.setOpaque(false);
        JPanel choices = new JPanel(new BorderLayout(10, 0));
        choices.setOpaque(false);
        choices.add(GameUI.button("Close", null, false, close), BorderLayout.WEST);
        JButton play = GameUI.button(choice, null, true, action);
        choices.add(play, BorderLayout.CENTER);
        actions.add(GameUI.button("Next", null, true, () -> {
            dialogue.setText(storyText(last));
            pages.show(actions, "choices");
        }), "next");
        actions.add(choices, "choices");
        panel.add(actions);
        add(GameUI.exterior(image, panel));
    }

    private String storyText(String line) {
        return "<html><body style='width:220px'>" + line + "</body></html>";
    }
}
