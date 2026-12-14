import javax.swing.*;
import java.awt.*;

public class ShelfUI extends JPanel {
    private final Supermarket supermarket;
    private final Art art;

    private final CardLayout pages = new CardLayout();
    private final JPanel content = new JPanel(pages);

    private int selectedShelf = 0;

    // --- LOAD SHELF ---
    private final JLabel loadType = GameUI.label("", 16);
    private final JLabel loadStock = GameUI.label("", 16);
    private final JLabel loadShelf = GameUI.label("", 16);
    private final JLabel loadAmount = GameUI.label("", 16);
    private final JLabel loadAfter = GameUI.label("", 16);
    private int currentLoadAmount = 0;

    // --- NEW SHELF ---


    public ShelfUI(Supermarket supermarket, Art art) {
        super(new BorderLayout(16, 16));
        this.supermarket = supermarket;
        this.art = art;

        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        content.add(createLoadPanel(), "load");
        content.add(createNewPanel(), "new");
        add(content, BorderLayout.CENTER);
    }

    private JPanel infoRow(String label, JComponent value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        JLabel titleLabel = GameUI.label(label, 18);
        row.add(titleLabel, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    private JPanel createAmountSwitcher() {
        JPanel amount = new JPanel(new GridLayout(1, 4));
        amount.setOpaque(false);
        amount.setMaximumSize(new Dimension(180, Integer.MAX_VALUE));

        amount.add(GameUI.button("-", null, false, () -> {

        }));

        amount.add(loadAmount);

        amount.add(GameUI.button("+", null, false, () -> {

        }));

        amount.add(GameUI.button("Max", null, false, () -> {

        }));

        return amount;
    }

    private JPanel createLoadPanel() {
        JPanel details = GameUI.card();
        details.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        details.add(infoRow("Type", loadType));
        details.add(infoRow("In Stock", loadStock));
        details.add(infoRow("On shelf", loadShelf));
        details.add(infoRow("Amount", createAmountSwitcher()));
        details.add(infoRow("After Load", loadAfter));

        return details;
    }

    private JPanel createNewPanel() {
        // Shelves
        // Cost
        // Cash Now
        // Cash After
        return GameUI.card();
    }

    private void showLoadPanel() {
        pages.show(content, "load");
    }

    private void showNewPanel() {
        pages.show(content, "new");
    }

    private void refreshLoadPanel() {
        Item shelf = supermarket.getItem(selectedShelf);
        if (shelf == null) return;
        Item.Type type = shelf.getType();

        int max = Supermarket.SHELF_CAPACITY - shelf.getAmount();


        loadType.setText(type.toString());
        loadStock.setText(Integer.toString(supermarket.getStock(type)));
        loadShelf.setText("%d/%d".formatted(shelf.getAmount(), Supermarket.MAX_SHELVES));

        // Load amount +, -, Max
    }

    private void refreshNewPanel() {

    }

    private void refresh() {

    }

    // shelfIndex = supermarket.countShelves() for new shelf
    void open(Component parent, Art art, int shelfIndex) {
        selectedShelf = shelfIndex;
        refresh();

        boolean load = selectedShelf < supermarket.countShelves();
        if (load) showLoadPanel();
        else showNewPanel();

        String title = load ? "Shelf %d".formatted(shelfIndex + 1) : "New Shelf";
        Submenu.open(parent, title, art.leaf, this, 480, 360);
    }
}
