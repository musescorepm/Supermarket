import javax.swing.*;
import javax.swing.text.DefaultFormatter;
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
    private final JLabel inventoryImage = new JLabel();
    private final JLabel inventoryName = GameUI.label("", 20);
    private final JLabel inventoryMarketPrice = GameUI.label("", 16);
    private final JLabel inventorySellingPrice = GameUI.label("", 16);
    private final JLabel inventoryStock = GameUI.label("", 16);
    private final JLabel inventoryShelf = GameUI.label("", 16);
    private final JLabel profit = GameUI.label("", 16);
    private final JSpinner newPrice = new JSpinner(new SpinnerNumberModel(1.0, 0.01, 999.99, 0.1));
    private final JButton savePriceButton = GameUI.button("Save Price", null, true, this::savePrice);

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

        // Select default items
        selectProduct(Item.Type.CUCUMBER);
        inventoryList.setSelectedIndex(0);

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
        details.add(createHeader(productImage, productName, 64));
        details.add(Box.createVerticalStrut(8));

        // Info rows
        details.add(infoRow("Market Price", marketPrice));
        details.add(infoRow("Selling Price", sellingPrice));
        details.add(infoRow("In Stock", stock));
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

    private JPanel createHeader(JLabel image, JLabel name, int height) {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        header.add(image);
        header.add(name);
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
        inventoryList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refreshInventoryDetails();
            }
        });
        JScrollPane scroll = new JScrollPane(inventoryList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setColumnHeaderView(createInventoryHeader());
        return scroll;
    }

    private JPanel createInventoryDetailsCard() {
        JPanel details = GameUI.card();
        details.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        details.setPreferredSize(new Dimension(250, 0));
        details.add(Box.createVerticalStrut(6));

        // Header
        details.add(createHeader(inventoryImage, inventoryName, 48));  // Less height to make it fit
        details.add(Box.createVerticalStrut(8));

        // Info rows
        details.add(infoRow("Market Price", inventoryMarketPrice));
        details.add(infoRow("Selling Price", inventorySellingPrice));
        details.add(infoRow("In Stock", inventoryStock));
        details.add(infoRow("On shelves", inventoryShelf));
        details.add(Box.createVerticalStrut(12));

        // New price (always display 2 decimals)
        newPrice.setEditor(new JSpinner.NumberEditor(newPrice, "0.00"));
        newPrice.addChangeListener(e -> updateProfit());
        details.add(infoRow("New Price", newPrice));
        details.add(infoRow("Profit", profit));details.add(Box.createVerticalStrut(6));

        // NOTE: Update the spinner value immediately when valid input is typed
        // This allows typed price to be immediately used for updating profit
        JSpinner.NumberEditor editor = (JSpinner.NumberEditor) newPrice.getEditor();
        DefaultFormatter formatter = (DefaultFormatter) editor.getTextField().getFormatter();
        formatter.setCommitsOnValidEdit(true);

        savePriceButton.setMaximumSize(new Dimension(150, 36));
        savePriceButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        details.add(savePriceButton);

        return details;
    }

    // NOTE: Big refresh after these two methods!
    // Otherwise, the data may not be synced!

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

    private void savePrice() {
        try {
            newPrice.commitEdit();
        } catch (ParseException e) {
            return;
        }

        Item.Type type = inventoryList.getSelectedValue();
        if (type == null) return;

        double price = ((Number) newPrice.getValue()).doubleValue();
        price = (double) Math.round(price * 100) / 100;
        supermarket.setSellPrice(type, price);
        refresh();
    }

    private void updateTotal() {
        int amount = (int) quantity.getValue();
        double cost = selectedType.getMarketPrice() * amount;
        total.setText("$%,.2f".formatted(cost));
    }

    private void updateProfit() {
        Item.Type type = inventoryList.getSelectedValue();
        if (type == null) return;

        double price = ((Number) newPrice.getValue()).doubleValue();
        price = (double) Math.round(price * 100) / 100;

        // Same price, no need to save
        savePriceButton.setEnabled(Math.abs(price - supermarket.getSellPrice(type)) >= 0.01);

        double d = (double) Math.round((price - type.getMarketPrice()) * 100) / 100;
        if (d > 0) profit.setText("+$%,.2f".formatted(d));
        else if (d < 0) profit.setText("-$%,.2f".formatted(-d));
        else profit.setText("$0.00");

        // Show different color base on profit
        if (d >= price * 0.2) profit.setForeground(GameUI.ACCENT);
        else if (d >= 0)      profit.setForeground(GameUI.MUTED);
        else                  profit.setForeground(GameUI.DEBT);
    }

    private void refreshBuyDetails() {
        productImage.setIcon(productIcon(selectedType, 64));
        productName.setText(selectedType.toString());
        marketPrice.setText("$%,.2f".formatted(selectedType.getMarketPrice()));
        sellingPrice.setText("$%,.2f".formatted(supermarket.getSellPrice(selectedType)));
        stock.setText(Integer.toString(supermarket.getStock(selectedType)));
        updateTotal();
    }

    private void refreshInventoryDetails() {
        Item.Type type = inventoryList.getSelectedValue();
        if (type == null) return;

        inventoryImage.setIcon(productIcon(type, 48));
        inventoryName.setText(type.toString());
        inventoryMarketPrice.setText("$%,.2f".formatted(type.getMarketPrice()));
        inventorySellingPrice.setText("$%,.2f".formatted(supermarket.getSellPrice(type)));
        inventoryStock.setText(Integer.toString(supermarket.getStock(type)));
        inventoryShelf.setText(Integer.toString(supermarket.getShelfStock(type)));
        newPrice.setValue(supermarket.getSellPrice(type));
        updateProfit();
    }

    private void selectProduct(Item.Type type) {
        if (selectedType == type) return;
        if (selectedType != null) {
            productButtons.get(selectedType).setSelected(false);
        }
        selectedType = type;
        productButtons.get(type).setSelected(true);

        refreshBuyDetails();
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
        refreshBuyDetails();
        refreshInventoryDetails();
    }

    void open(Component parent) {
        refresh();
        Submenu.open(parent, "Inventory", art.leaf, this);
    }
}