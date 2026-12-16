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
                "Your father left you nothing, except...",
                "...for a debt of $%,.2f!".formatted(-supermarket.getBalance()),
                "Your goal is to pay off this debt, and earn $%,.2f.".formatted(Game.WIN_MONEY),
                "However, you will go bankrupt if your balance reaches -$%,.2f!".formatted(-Game.LOSE_MONEY),
                "Stock your shelves, set fair prices and make your store popular.",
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
