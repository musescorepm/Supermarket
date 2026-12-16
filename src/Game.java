import javax.swing.*;
import java.awt.*;

public class Game {
    public static final double LOSE_MONEY = -100000;
    public static final double WIN_MONEY = 200000;

    private static final Art art = new Art();
    private static final Music bgm = new Music("Overworld_Day.wav");
    private final Supermarket supermarket = new Supermarket();
    private final InventoryUI inventory = new InventoryUI(supermarket, art);
    private final MessagesUI messages = new MessagesUI(supermarket.getAnnouncements());
    private final FinanceUI finance = new FinanceUI(supermarket.getJournal());
    private final HiringUI hiring = new HiringUI(supermarket.getHiring());
    private final CardLayout stages = new CardLayout();
    private final JPanel screens = new JPanel(stages);
    private final TitlePanel title = new TitlePanel(art, this::startGame);
    private final StorePanel store = new StorePanel(art, supermarket, this);
    private boolean won;  // You can still lose after winning

    Game() {
        screens.add(title, "title");
        screens.add(new StoryPanel(art, supermarket, this::enterStore), "story");
        screens.add(store, "store");
        screens.add(new EndingPanel(art.win, "You won!",
                "Through unremitting efforts, you have finally made your supermarket into a larger and stronger business. The debt is gone, and you've reached $%,.0f.".formatted(WIN_MONEY),
                "Outside, your customers have hung bunting across the shop. Someone asks if you'll still open tomorrow.",
                "Continue playing", this::enterStore, this::close), "win");
        screens.add(new EndingPanel(art.lose, "Bankrupt",
                "The debt has reached $%,.0f. You switch off the lights and lock the shop for the last time.".formatted(-LOSE_MONEY),
                "What would you do differently on day one?",
                "Restart", this::restart, this::close), "lose");
        new Cheats(supermarket).listen();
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
        supermarket.setName(name);
        bgm.loop();
        supermarket.getAnnouncements().addMessage(new Message(supermarket.getDay(), "Tim", "Message", "Welcome",
                "Welcome to Supermarket simulator, where you try to pay off your 50 000 dollar debt, and become rich."));
        stages.show(screens, "story");
    }

    private void enterStore() {
        stages.show(screens, "store");
        checkEnding();
    }

    void checkEnding() {
        if (store.isOpening()) return;

        double balance = supermarket.getBalance();
        boolean lost = balance <= LOSE_MONEY;
        if (!lost && (won || balance < WIN_MONEY)) return;
        if (!lost) won = true;

        // Close any submenu beofre ending
        JRootPane root = screens.getRootPane();
        if (root != null && root.getGlassPane() instanceof Submenu menu)
            menu.close();

        bgm.stop();
        if (lost) {
            Music sound = new Music("Lose.wav");
            sound.start();
        } else {
            Music sound = new Music("Win.wav");
            sound.start();
        }
        
        stages.show(screens, lost ? "lose" : "win");
    }

    private void close() {
        System.exit(0);
    }

    private void restart() {
        JRootPane root = screens.getRootPane();

        // Start a new game by creating a new game object and hand over the root
        Game newGame = new Game();
        root.setContentPane(newGame.screens);
        root.revalidate();
        root.repaint();
        newGame.title.focusName();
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
        if (store.isOpening() || store.getRootPane().getGlassPane().isVisible()) return;
        new Opening(supermarket).start(store);
    }
}
