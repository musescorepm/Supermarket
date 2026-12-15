import tool.Text;

import javax.swing.*;
import java.awt.*;
import java.util.EnumMap;

public class ShelfUI extends JPanel {
    private final Supermarket supermarket;
    private final Art art;

    private final CardLayout pages = new CardLayout();
    private final JPanel content = new JPanel(pages);
    private Runnable closeMenu;

    private int selectedShelf = 0;

    // --- LOAD SHELF ---
    private final JLabel loadType = GameUI.label("", 16);
    private final JLabel loadStock = GameUI.label("", 16);
    private final JLabel loadShelf = GameUI.label("", 16);
    private final JLabel loadAmount = GameUI.label("", 16);
    private final JLabel loadAfter = GameUI.label("", 16);
    private final JLabel remainingStock = GameUI.label("", 16);

    private final JButton decreaseButton = GameUI.button("-", null, false, () -> changeAmount(-1));
    private final JButton increaseButton = GameUI.button("+", null, false, () -> changeAmount(1));
    private final JButton maxButton = GameUI.button("Max", null, false, this::setMaxAmount);
    private final JButton loadButton = GameUI.button("Load Items", null, true, this::loadItems);
    private final JButton emptyButton = GameUI.button("Empty Shelf", null, false, this::emptyShelf);

    private Item.Type selectedType;
    private final EnumMap<Item.Type, JButton> productButtons = new EnumMap<>(Item.Type.class);
    private int currentLoadAmount = 0;

    // --- NEW SHELF ---
    private final JLabel shelvesOwned = GameUI.label("", 16);
    private final JLabel shelfCost = GameUI.label("", 16);
    private final JLabel cashNow = GameUI.label("", 16);
    private final JLabel cashAfter = GameUI.label("", 16);
    private final JButton buyButton = GameUI.button("Buy Shelf", null, true, this::buyShelf);

    public ShelfUI(Supermarket supermarket, Art art) {
        super(new BorderLayout(16, 16));
        this.supermarket = supermarket;
        this.art = art;

        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        content.setOpaque(false);
        content.add(createLoadPanel(), "load");
        content.add(createNewPanel(), "new");
        add(content, BorderLayout.CENTER);
    }

    private JPanel infoRow(String label, JComponent value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        JLabel titleLabel = GameUI.label(label, 16);
        row.add(titleLabel, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    private JPanel createAmountSwitcher() {
        JPanel amount = new JPanel(new GridLayout(1, 4, 6, 0));
        amount.setOpaque(false);
        amount.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        for (JButton button : new JButton[]{decreaseButton, increaseButton, maxButton}) {
            button.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        }
        loadAmount.setText("0");
        loadAmount.setHorizontalAlignment(SwingConstants.CENTER);
        amount.add(decreaseButton);
        amount.add(loadAmount);
        amount.add(increaseButton);
        amount.add(maxButton);

        return amount;
    }

    private JPanel createProductGrid() {
        JPanel grid = new JPanel(new GridLayout(4, 4, 10, 10));
        grid.setOpaque(false);

        for (Item.Type type : Item.Type.values()) {
            ImageIcon icon = art.getItemIcon(type, 44);
            JButton button = GameUI.button("", icon, false, () -> {
                selectProduct(type);
            });
            button.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
            button.setHorizontalTextPosition(SwingConstants.CENTER);
            button.setVerticalTextPosition(SwingConstants.BOTTOM);
            button.setFont(GameUI.font(15));
            button.setIconTextGap(2);
            button.setToolTipText(type.toString());
            grid.add(button);
            productButtons.put(type, button);
        }

        return grid;
    }

    private JPanel createLoadDetailsCard() {
        JPanel details = GameUI.card();
        details.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        details.setPreferredSize(new Dimension(312, 0));

        details.add(infoRow("Product", loadType));
        details.add(infoRow("Available stock", loadStock));
        details.add(infoRow("On shelf", loadShelf));
        details.add(Box.createVerticalStrut(8));
        details.add(infoRow("Amount", new JLabel()));
        details.add(createAmountSwitcher());
        details.add(Box.createVerticalStrut(12));
        details.add(infoRow("After load", loadAfter));
        details.add(infoRow("Remaining stock", remainingStock));
        details.add(Box.createVerticalStrut(16));
        for (JButton button : new JButton[]{loadButton, emptyButton}) {
            button.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            button.setAlignmentX(CENTER_ALIGNMENT);
        }
        details.add(loadButton);
        details.add(Box.createVerticalStrut(10));
        details.add(emptyButton);

        return details;
    }

    private JPanel createLoadPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setOpaque(false);

        panel.add(createProductGrid(), BorderLayout.CENTER);
        panel.add(createLoadDetailsCard(), BorderLayout.EAST);

        return panel;
    }

    private JPanel createNewPanel() {
        JPanel details = GameUI.card();
        details.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        details.add(infoRow("Shelves owned", shelvesOwned));
        details.add(infoRow("Purchase price", shelfCost));
        details.add(Box.createVerticalStrut(16));
        details.add(infoRow("Cash now", cashNow));
        details.add(infoRow("Cash after", cashAfter));
        details.add(Box.createVerticalStrut(16));
        buyButton.setAlignmentX(CENTER_ALIGNMENT);
        details.add(buyButton);
        return details;
    }

    private void showLoadPanel() {
        pages.show(content, "load");
    }

    private void showNewPanel() {
        pages.show(content, "new");
    }

    private void refreshProductGrid() {
        Item shelf = supermarket.getItem(selectedShelf);
        for (Item.Type type : Item.Type.values()) {
            JButton button = productButtons.get(type);
            int stock = supermarket.getStock(type);

            button.setText(String.valueOf(stock));
            boolean compatible = shelf.isEmpty() || shelf.getType() == type;
            button.setEnabled(compatible && stock > 0);
            button.setSelected(selectedType == type);
        }
    }

    private void refreshLoadAmount() {
        Item shelf = supermarket.getItem(selectedShelf);
        int max = getMaxLoadAmount();
        currentLoadAmount = Math.clamp(currentLoadAmount, 0, max);

        loadAmount.setText(String.valueOf(currentLoadAmount));
        loadAfter.setText(selectedType == null ? "—" : "%d / %d".formatted(shelf.getAmount() + currentLoadAmount, Supermarket.SHELF_CAPACITY));
        remainingStock.setText(selectedType == null ? "—" : String.valueOf(supermarket.getStock(selectedType) - currentLoadAmount));
        decreaseButton.setEnabled(currentLoadAmount > 0);
        increaseButton.setEnabled(currentLoadAmount < max);
        maxButton.setEnabled(currentLoadAmount < max);
        loadButton.setEnabled(currentLoadAmount > 0 && currentLoadAmount <= max);
    }

    private void refreshLoadPanel() {
        Item shelf = supermarket.getItem(selectedShelf);
        refreshProductGrid();
        emptyButton.setVisible(!shelf.isEmpty());
        loadButton.setText(shelf.isEmpty() ? "Load Items" : "Restock");

        if (selectedType == null) {
            loadType.setText("No stock available");
            loadStock.setText("0");
            loadShelf.setText("0 / %d".formatted(Supermarket.SHELF_CAPACITY));

            currentLoadAmount = 0;
            refreshLoadAmount();
            return;
        }

        int stock = supermarket.getStock(selectedType);
        loadType.setText(selectedType.toString());
        loadStock.setText(String.valueOf(stock));
        loadShelf.setText("%d / %d".formatted(shelf.getAmount(), Supermarket.SHELF_CAPACITY));
        refreshLoadAmount();
    }

    private void refreshNewPanel() {
        int owned = supermarket.countShelves();
        double cost = supermarket.nextShelfPrice();
        double balance = supermarket.getBalance();

        shelvesOwned.setText("%d / %d".formatted(owned, Supermarket.MAX_SHELVES));
        shelfCost.setText(Text.cash(cost));
        cashNow.setText(Text.cash(balance));
        cashAfter.setText(Text.cash(balance - cost));
    }

    private void refresh() {
        if (selectedShelf < supermarket.countShelves())
            refreshLoadPanel();
        else
            refreshNewPanel();
    }

    private void selectProduct(Item.Type type) {
        if (selectedType == type) return;
        selectedType = type;
        currentLoadAmount = 0;
        refreshLoadPanel();
    }

    private void changeAmount(int delta) {
        currentLoadAmount = Math.clamp(currentLoadAmount + delta, 0, getMaxLoadAmount());
        refreshLoadAmount();
    }

    private void setMaxAmount() {
        currentLoadAmount = getMaxLoadAmount();
        refreshLoadAmount();
    }

    private void loadItems() {
        boolean success = supermarket.fillShelf(selectedShelf, selectedType, currentLoadAmount);
        if (success) {
            closeMenu.run();
        } else {
            refreshLoadPanel();
        }
    }

    private void emptyShelf() {
        supermarket.emptyShelf(selectedShelf);
        currentLoadAmount = 0;
        refreshLoadPanel();
    }

    private void buyShelf() {
        if (supermarket.buyShelf()) {
            closeMenu.run();
        }
    }

    // shelfIndex = supermarket.countShelves() for new shelf
    void open(Component parent, Art art, int shelfIndex) {
        currentLoadAmount = 0;
        selectedShelf = shelfIndex;
        boolean load = selectedShelf < supermarket.countShelves();
        if (load) {
            Item shelf = supermarket.getItem(selectedShelf);
            // Auto select the first available product if the shelf is empty
            selectedType = shelf.isEmpty() ? firstAvailableProduct() : shelf.getType();
        }
        refresh();

        if (load) showLoadPanel();
        else showNewPanel();

        String title = load ? "Shelf %d".formatted(shelfIndex + 1) : "New Shelf";
        int width = load ? 772 : 460;
        int height = load ? 500 : 360;
        closeMenu = Submenu.open(parent, title, art.leaf, this, width, height);
    }

    // Helpers
    private Item.Type firstAvailableProduct() {
        for (Item.Type type : Item.Type.values()) {
            if (supermarket.getStock(type) > 0)
                return type;
        }
        return null;
    }

    private int getMaxLoadAmount() {
        if (selectedType == null) return 0;

        Item shelf = supermarket.getItem(selectedShelf);
        int stock = supermarket.getStock(selectedType);
        int space = Supermarket.SHELF_CAPACITY - shelf.getAmount();
        return Math.min(stock, space);
    }
}
