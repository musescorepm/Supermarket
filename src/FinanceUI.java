import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import tool.Text;
import java.util.List;

public class FinanceUI extends JPanel {
    private final JPanel contentCard = GameUI.card();
    private String activeTab = "BALANCE";
    private Journal journal = new Journal();

    public FinanceUI() {
        super(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);

        JPanel tabButtons = new JPanel(new GridLayout(1, 3, 10, 0));
        tabButtons.setOpaque(false);

        JButton balanceBtn = GameUI.button("Balance Sheet", null, true, () -> switchTab("BALANCE"));
        JButton incomeBtn = GameUI.button("Income Statement", null, false, () -> switchTab("INCOME"));
        JButton journalBtn = GameUI.button("General Journal", null, false, () -> switchTab("JOURNAL"));

        tabButtons.add(balanceBtn);
        tabButtons.add(incomeBtn);
        tabButtons.add(journalBtn);

        topBar.add(tabButtons, BorderLayout.CENTER);
        add(topBar, BorderLayout.NORTH);
        add(contentCard, BorderLayout.CENTER);
        showBalanceSheet();
    }

    private void switchTab(String tab) {
        this.activeTab = tab;
        contentCard.removeAll();

        switch (tab) {
            case "BALANCE" -> showBalanceSheet();
            case "INCOME" -> showIncomeStatement();
            case "JOURNAL" -> showGeneralJournal();
        }

        contentCard.revalidate();
        contentCard.repaint();
    }

    private void showBalanceSheet() {
        JPanel columns = new JPanel(new GridLayout(1, 2, 32, 0));
        columns.setOpaque(false);
        columns.setAlignmentX(LEFT_ALIGNMENT);

        // --- LEFT SIDE: ASSETS ---
        JPanel leftCol = new JPanel();
        leftCol.setOpaque(false);
        leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));

        leftCol.add(sectionTitle("Assets:"));
        leftCol.add(Box.createVerticalStrut(10));
        leftCol.add(row("Merchandise Inventory", journal.mi));
        leftCol.add(Box.createVerticalStrut(8));
        leftCol.add(row("Cash", journal.cash));
        leftCol.add(Box.createVerticalStrut(8));
        leftCol.add(row("Accounts Receivable", journal.ar));
        leftCol.add(Box.createVerticalStrut(8));
        leftCol.add(row("Supplies", journal.supplies));
        leftCol.add(Box.createVerticalStrut(8));
        leftCol.add(row("Building", journal.building));
        leftCol.add(Box.createVerticalStrut(8));
        leftCol.add(row("Equipment", journal.equipment));
        leftCol.add(Box.createVerticalStrut(8));
        leftCol.add(row("Land", journal.land));

        double totalAssets = journal.mi + journal.cash + journal.ar + journal.supplies+ journal.building + journal.equipment + journal.land;
        leftCol.add(Box.createVerticalStrut(12));
        leftCol.add(totalRow("Total Assets", totalAssets));

        // --- RIGHT SIDE: LIABILITIES & OWNER'S EQUITY ---
        JPanel rightCol = new JPanel();
        rightCol.setOpaque(false);
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));

        rightCol.add(sectionTitle("Liabilities:"));
        rightCol.add(Box.createVerticalStrut(10));
        rightCol.add(row("Accounts Payable", journal.ap));
        rightCol.add(Box.createVerticalStrut(8));
        rightCol.add(row("Bank Loan", journal.loan));
        rightCol.add(Box.createVerticalStrut(8));
        rightCol.add(row("Mortgage", journal.mortgage));

        double totalLiabilities = journal.ap + journal.loan + journal.mortgage;
        rightCol.add(Box.createVerticalStrut(12));
        rightCol.add(totalRow("Total Liabilities", totalLiabilities));

        rightCol.add(Box.createVerticalStrut(20));
        rightCol.add(sectionTitle("Owner's Equity:"));
        rightCol.add(Box.createVerticalStrut(10));
        double capital = totalAssets - totalLiabilities;
        rightCol.add(row("Owner's Capital", capital));
        rightCol.add(Box.createVerticalStrut(12));
        rightCol.add(totalRow("Total L & OE", totalLiabilities + capital));

        columns.add(leftCol);
        columns.add(rightCol);
        contentCard.add(columns);
    }

    private JLabel sectionTitle(String text) {
        JLabel title = GameUI.label(text, 24);
        title.setAlignmentX(LEFT_ALIGNMENT);
        return title;
    }

    private JPanel row(String name, double amount) {
        JPanel line = new JPanel(new BorderLayout());
        line.setOpaque(false);
        line.setAlignmentX(LEFT_ALIGNMENT);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        line.add(GameUI.label(name, 16), BorderLayout.WEST);
        line.add(GameUI.label(String.format("$%.2f", amount), 16), BorderLayout.EAST);
        return line;
    }

    private JPanel totalRow(String name, double amount) {
        JPanel line = row(name, amount);
        line.setBorder(BorderFactory.createMatteBorder(1, 0, 2, 0, GameUI.INK));
        return line;
    }

    private void showIncomeStatement() {
        LinkedHashMap<String, Double> incomes = new LinkedHashMap<>();
        LinkedHashMap<String, Double> expenses = new LinkedHashMap<>();

        // 1. Scan journal entries using your exact Journal.java rules
        for (Transaction t : journal.getEntries()) {
            if (t == null) continue;
            String debit = t.getDebit().toLowerCase();
            String credit = t.getCredit().toLowerCase();
            double value = t.getValue();

            // Expenses & COGS
            if (debit.equals("c.o.g.s.") || debit.equals("cogs") || debit.equals("cost of goods sold") || debit.equals("c.o.g.s")) {
                expenses.merge("cost of goods sold", value, Double::sum);
            } else if (debit.contains("expense")) {
                expenses.merge(debit, value, Double::sum);
            }

            // Revenues
            if (credit.equals("fees earned")) {
                incomes.merge("sales income", value, Double::sum);
            } else if (credit.contains("income") || credit.contains("earned")) {
                incomes.merge(credit, value, Double::sum);
            }
        }

        // 2. Build the UI using your right-aligned row() and totalRow() helpers
        contentCard.add(sectionTitle("Income Statement"));
        contentCard.add(Box.createVerticalStrut(14));

        // Revenue Section
        JLabel revHeader = GameUI.label("REVENUE", 16);
        revHeader.setAlignmentX(LEFT_ALIGNMENT);
        contentCard.add(revHeader);
        contentCard.add(Box.createVerticalStrut(6));

        double totalRev = 0;
        if (incomes.isEmpty()) {
            contentCard.add(row("No revenue recorded", 0.0));
        } else {
            for (var entry : incomes.entrySet()) {
                totalRev += entry.getValue();
                contentCard.add(row(Text.capitalize(entry.getKey()), entry.getValue()));
                contentCard.add(Box.createVerticalStrut(6));
            }
        }
        contentCard.add(totalRow("Total Revenues", totalRev));
        contentCard.add(Box.createVerticalStrut(16));

        // Expenses Section
        JLabel expHeader = GameUI.label("EXPENSES", 16);
        expHeader.setAlignmentX(LEFT_ALIGNMENT);
        contentCard.add(expHeader);
        contentCard.add(Box.createVerticalStrut(6));

        double totalExp = 0;
        if (expenses.isEmpty()) {
            contentCard.add(row("No expenses recorded", 0.0));
        } else {
            for (var entry : expenses.entrySet()) {
                totalExp += entry.getValue();
                contentCard.add(row(Text.capitalize(entry.getKey()), entry.getValue()));
                contentCard.add(Box.createVerticalStrut(6));
            }
        }
        contentCard.add(totalRow("Total Expenses", totalExp));
        contentCard.add(Box.createVerticalStrut(16));

        // Net Income / Net Loss
        double net = totalRev - totalExp;
        String netLabel = net >= 0 ? "Net Income" : "Net Loss";
        JPanel netRow = totalRow(netLabel, net);
        if (net < 0) {
            for (Component c : netRow.getComponents()) {
                if (c instanceof JLabel lbl) lbl.setForeground(GameUI.DEBT);
            }
        }
        contentCard.add(netRow);
    }


    private void showGeneralJournal() {
        contentCard.add(sectionTitle("General Journal"));
        contentCard.add(Box.createVerticalStrut(12));

        List<Transaction> entries = journal.getEntries();
        // Get transactions from the journal

        if (entries.isEmpty()) {
            JLabel empty = GameUI.label("No journal entries recorded yet.", 17);
            empty.setAlignmentX(LEFT_ALIGNMENT);
            contentCard.add(empty);
            return;
        }

        // Scrollable container for all journal transactions
        JPanel table = new JPanel();
        table.setOpaque(false);
        table.setLayout(new BoxLayout(table, BoxLayout.Y_AXIS));

        // 1. Table Column Header Row
        table.add(journalHeaderRow());
        table.add(Box.createVerticalStrut(6));

        // 2. Two-line accounting entry per Transaction (Debit line + indented Credit line)
        for (Transaction t : entries) {
            if (t == null) continue;
            table.add(journalEntryBlock(t));
            table.add(Box.createVerticalStrut(6));
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setAlignmentX(LEFT_ALIGNMENT);

        contentCard.add(scroll);
    }

    private JPanel journalHeaderRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 10, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        row.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, GameUI.INK));

        JLabel date = GameUI.label("Date", 16);
        JLabel acct = GameUI.label("Accounts", 16);
        JLabel deb  = GameUI.label("Debits", 16);
        JLabel cred = GameUI.label("Credits", 16);

        deb.setHorizontalAlignment(SwingConstants.RIGHT);
        cred.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(date);
        row.add(acct);
        row.add(deb);
        row.add(cred);
        return row;
    }

    private JPanel journalEntryBlock(Transaction t) {
        JPanel block = new JPanel(new GridLayout(2, 4, 10, 2));
        block.setOpaque(false);
        block.setAlignmentX(LEFT_ALIGNMENT);
        block.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        block.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xD8D0B8)),
                BorderFactory.createEmptyBorder(2, 0, 4, 0)
        ));

        String amount = String.format("$%.2f", t.getValue());

        // Row 1: Date | Debit Account | Debit Amount | (blank)
        JLabel dateLbl = GameUI.label("Day " + t.getDate(), 15);
        JLabel debitAcct = GameUI.label(t.getDebit(), 15);
        JLabel debitAmt = GameUI.label(amount, 15);
        debitAmt.setHorizontalAlignment(SwingConstants.RIGHT);

        // Row 2: (blank) | Indented Credit Account | (blank) | Credit Amount
        JLabel creditAcct = GameUI.label("      " + t.getCredit(), 15);
        JLabel creditAmt = GameUI.label(amount, 15);
        creditAmt.setHorizontalAlignment(SwingConstants.RIGHT);

        block.add(dateLbl);
        block.add(debitAcct);
        block.add(debitAmt);
        block.add(new JLabel());

        block.add(new JLabel());
        block.add(creditAcct);
        block.add(new JLabel());
        block.add(creditAmt);

        return block;
    }


    public void open(Component parent, Art art) {
        Submenu.open(parent, "Finance", art.hiring, this); // Replace art.hiring with your finance icon
    }
}
