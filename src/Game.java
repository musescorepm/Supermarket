import javax.swing.*;
import java.awt.*;

public class Game {
    private final Art art = new Art();
    private final Supermarket supermarket = new Supermarket();
    private final InventoryUI inventory = new InventoryUI(supermarket, art);
    private final MessagesUI messages = new MessagesUI(supermarket.getAnnouncements());
    private final FinanceUI finance = new FinanceUI(supermarket.getJournal());
    private final HiringUI hiring = new HiringUI(supermarket.getHiring());
    private final CardLayout stages = new CardLayout();
    private final JPanel screens = new JPanel(stages);
    private final TitlePanel title = new TitlePanel(art, this::startGame);
    private final StorePanel store = new StorePanel(art, supermarket, this);

    Game() {
        screens.add(title, "title");
        screens.add(new StoryPanel(art, supermarket, this::enterStore), "story");
        screens.add(store, "store");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Game().showWindow());
    }

    private void showWindow() {
        JFrame frame = new JFrame("Supermarket");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setIconImage(art.leaf.getImage());
        frame.setContentPane(screens);
        frame.setMinimumSize(new Dimension(920, 620));
        frame.setSize(1280, 800);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        title.focusName();
    }

    private void startGame(String name) {
        // DEMO: Remove all demos after!
        // Supply all six racks until the store has a shelf purchase screen.
        for (int i = supermarket.countShelves(); i < Supermarket.MAX_SHELVES - 10; i++)
            supermarket.newShelf();
        supermarket.setName(name);
        supermarket.getAnnouncements().addMessage(new Message(supermarket.getDay(), "Tim", "Message", "Welcome",
                "Welcome to Supermarket simulator, where you try to pay off your 50 000 dollar debt, and become rich."));
        stages.show(screens, "story");
    }

    private void enterStore() {
        stages.show(screens, "store");
    }

    void showInventory() {
        inventory.open(store);
    }

    void showMessages() {
        messages.open(store, art);
    }

    void showFinance() {
        finance.open(store, art);
    }

    void showHiring() {
        hiring.open(store, art);
    }

    void openSupermarket() {
        // TODO
        Timer spawner = new Timer(1000,null);
        int[] count = {0};
        spawner.addActionListener(e -> {
            store.addShopper();
            count[0]++;
            if (count[0] > 5) {
                spawner.stop();
            }

        });
        spawner.start();
    }
}
