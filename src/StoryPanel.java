import javax.swing.*;
import java.awt.*;

public class StoryPanel extends JPanel {
    private final String[] story;
    private final JLabel dialogue = GameUI.label("", 20);
    private int storyIndex;

    public StoryPanel(Art art, Supermarket supermarket, Runnable enterStore) {
        super(new BorderLayout());
        story = new String[] {
                "You've inherited the keys to your father's supermarket.",
                "The store comes with a debt of $%,.2f.".formatted(-supermarket.getBalance()),
                "Stock your shelves, set fair prices and earn a five-star rating.",
                "Good Luck!"
        };
        JPanel panel = GameUI.card();
        panel.add(GameUI.label("First day", 28));
        panel.add(Box.createVerticalStrut(16));
        dialogue.setText(storyText());
        panel.add(dialogue);
        panel.add(Box.createVerticalStrut(24));

        JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
        actions.setOpaque(false);
        actions.add(GameUI.button("Skip", null, false, enterStore));
        actions.add(GameUI.button("Next", null, true, () -> {
            storyIndex++;
            if (storyIndex == story.length)
                enterStore.run();
            else
                dialogue.setText(storyText());
        }));
        panel.add(actions);
        add(GameUI.exterior(art, panel));
    }

    private String storyText() {
        return "<html><body style='width:220px'>" + story[storyIndex] + "</body></html>";
    }
}
