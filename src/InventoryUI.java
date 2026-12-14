import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.text.ParseException;
import java.util.EnumMap;

public class InventoryUI extends JPanel {
    private final Supermarket supermarket;
    private final Art art;

    private final JButton buyTab = GameUI.button("Buy Items", null, false, this::showBuyTab);
    private final JButton stockTab = GameUI.button("Inventory", null, false, this::showStockTab);
    private final JLabel cash = GameUI.label("", 20);
    private final CardLayout pages = new CardLayout();
    private final JPanel content = new JPanel(pages);

    private Item.Type selectedType = null;

    // --- BUY ---
    private final EnumMap<Item.Type, JButton> productButtons = new EnumMap<>(Item.Type.class);
    private final JLabel productImage = new JLabel();
    private final JLabel productName = GameUI.label("", 22);
    private final JLabel marketPrice = GameUI.label("", 16);
    private final JLabel sellingPrice = GameUI.label("", 16);
    private final JLabel stock = GameUI.label("", 16);
    private final JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JLabel total = GameUI.label("", 18);
    private final JButton purchaseButton = GameUI.button("Purchase", null, true, this::purchase);

    // --- INVENTORY ---
    private final JList<Item.Type> inventoryList = new JList<>(Item.Type.values());
    private final EnumMap<Item.Type, ImageIcon> inventoryIcons = new EnumMap<>(Item.Type.class);

    private class InventoryRow extends JPanel implements ListCellRenderer<Item.Type> {
        private final JLabel name = GameUI.label("", 15);
        private final JLabel stock = GameUI.label("", 15);
        private final JLabel shelf = GameUI.label("", 15);
        private final JLabel price = GameUI.label("", 15);

        InventoryRow() {
            super(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));

            add(name, BorderLayout.CENTER);
            JPanel details = new JPanel(new GridLayout(1, 3));
            details.setOpaque(false);
            details.setPreferredSize(new Dimension(200, 0));
            details.add(stock);
            details.add(shelf);
            details.add(price);
            add(details, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Item.Type> list, Item.Type type,
                                                      int index, boolean selected, boolean focused) {
            setBackground(selected ? GameUI.SELECTED : Color.WHITE);
            name.setText(type.toString());
            // Cache the icons to improve performance
            name.setIcon(inventoryIcons.computeIfAbsent(type, t -> productIcon(t, 32)));
            stock.setText(Integer.toString(supermarket.getStock(type)));
            shelf.setText(Integer.toString(supermarket.getShelfStock(type)));
            price.setText("$%,.2f".formatted(supermarket.getSellPrice(type)));
            return this;
        }
    }

    InventoryUI(Supermarket supermarket, Art art) {
        super(new BorderLayout(16, 16));
        this.supermarket = supermarket;
        this.art = art;

        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        add(createTabs(), BorderLayout.NORTH);
        content.setOpaque(false);
        content.add(createBuyPanel(), "buy");
        content.add(createInventoryPanel(), "inventory");
        add(content, BorderLayout.CENTER);

        cash.setHorizontalAlignment(SwingConstants.RIGHT);
        add(cash, BorderLayout.SOUTH);

        selectProduct(Item.Type.CUCUMBER);
        showBuyTab();
    }

    private JPanel createTabs() {
        JPanel tabs = new JPanel(new GridLayout(1, 2, 12, 0));
        tabs.setOpaque(false);
        tabs.add(buyTab);
        tabs.add(stockTab);
        return tabs;
    }

    private JPanel createBuyPanel() {
        JPanel buy = new JPanel(new BorderLayout(20, 0));
        buy.setOpaque(false);
        buy.add(createProductGrid(), BorderLayout.CENTER);
        buy.add(createBuyDetailsCard(), BorderLayout.EAST);
        return buy;
    }

    private JPanel createInventoryPanel() {
        JPanel inventory = new JPanel(new BorderLayout(20, 0));
        inventory.setOpaque(false);
        inventory.add(createInventoryList(), BorderLayout.CENTER);
        inventory.add(createInventoryDetailsCard(), BorderLayout.EAST);
        return inventory;
    }

    private ImageIcon productIcon(Item.Type type, int size) {
        Image image = art.item(type);
        Image scaled = image.getScaledInstance(size, size, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    private JPanel createProductGrid() {
        JPanel grid = new JPanel(new GridLayout(4, 4, 12, 12));
        grid.setOpaque(false);

        for (Item.Type type : Item.Type.values()) {
            ImageIcon icon = productIcon(type, 48);
            JButton button = GameUI.button("", icon, false, () -> {
                selectProduct(type);
            });
            button.setToolTipText(type.toString());
            button.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
            grid.add(button);
            productButtons.put(type, button);
        }

        return grid;
    }

    private JPanel infoRow(String title, JComponent value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel titleLabel = GameUI.label(title, 18);
        row.add(titleLabel, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    private JPanel createBuyDetailsCard() {
        JPanel details = GameUI.card();
        details.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        details.setPreferredSize(new Dimension(344, 0));
        details.add(Box.createVerticalStrut(6));

        // Header
        details.add(createProductHeader());
        details.add(Box.createVerticalStrut(8));

        // Info rows
        details.add(infoRow("Market Price", marketPrice));
        details.add(infoRow("Selling Price", sellingPrice));
        details.add(infoRow("Stock", stock));
        quantity.addChangeListener(e -> updateTotal());
        details.add(infoRow("Quantity", quantity));
        details.add(infoRow("Total", total));
        details.add(Box.createVerticalStrut(12));

        // Purchase button
        purchaseButton.setMaximumSize(new Dimension(180, 42));
        purchaseButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        details.add(purchaseButton);

        return details;
    }

    private JPanel createProductHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        header.add(productImage);
        header.add(productName);
        return header;
    }

    private JPanel createInventoryHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(GameUI.SELECTED);
        header.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));

        header.add(GameUI.label("Product", 15), BorderLayout.CENTER);
        JPanel details = new JPanel(new GridLayout(1, 3));
        details.setOpaque(false);
        details.setPreferredSize(new Dimension(200, 22));
        details.add(GameUI.label("Stock", 15));
        details.add(GameUI.label("Shelf", 15));
        details.add(GameUI.label("Price", 15));
        header.add(details, BorderLayout.EAST);

        return header;
    }

    private JScrollPane createInventoryList() {
        inventoryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inventoryList.setFixedCellHeight(48);
        inventoryList.setCellRenderer(new InventoryRow());
        JScrollPane scroll = new JScrollPane(inventoryList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setColumnHeaderView(createInventoryHeader());
        return scroll;
    }

    private JPanel createInventoryDetailsCard() {
        JPanel details = GameUI.card();
        details.setPreferredSize(new Dimension(250, 0));
        return details;
    }

    private void purchase() {
        try {
            quantity.commitEdit();
        } catch (ParseException e) {
            return;
        }
        int amount = (int) quantity.getValue();
        Item item = new Item(selectedType, amount);
        boolean succeed = supermarket.purchaseItems(item);
        if (succeed) {
            refresh();
        }
    }

    private void updateTotal() {
        int amount = (int) quantity.getValue();
        double cost = selectedType.getMarketPrice() * amount;
        total.setText("$%,.2f".formatted(cost));
    }

    private void refreshDetails() {
        productImage.setIcon(productIcon(selectedType, 64));
        productName.setText(selectedType.toString());
        marketPrice.setText("$%,.2f".formatted(selectedType.getMarketPrice()));
        sellingPrice.setText("$%,.2f".formatted(supermarket.getSellPrice(selectedType)));
        stock.setText(Integer.toString(supermarket.getStock(selectedType)));
        updateTotal();
    }

    private void selectProduct(Item.Type type) {
        if (selectedType == type) return;
        if (selectedType != null) {
            productButtons.get(selectedType).setSelected(false);
        }
        selectedType = type;
        productButtons.get(type).setSelected(true);

        refreshDetails();
    }

    private void showBuyTab() {
        buyTab.setSelected(true);
        stockTab.setSelected(false);
        pages.show(content, "buy");
    }

    private void showStockTab() {
        buyTab.setSelected(false);
        stockTab.setSelected(true);
        pages.show(content, "inventory");
    }

    private void refresh() {
        double balance = supermarket.getBalance();
        if (balance >= 0)
            cash.setText("Cash: $%,.2f".formatted(balance));
        else
            cash.setText("Cash: -$%,.2f".formatted(-balance));
        cash.setForeground(balance >= 0 ? GameUI.INK : GameUI.DEBT);
        inventoryList.repaint();
        refreshDetails();
    }

    void open(Component parent) {
        refresh();
        Submenu.open(parent, "Inventory", art.leaf, this);
    }
}