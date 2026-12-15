import tool.Log;
import tool.Text;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class Journal {
    private final ArrayList<Transaction> journal = new ArrayList<>();
    public double mi = 0, cash = 0, ar = 0, building = 0, land = 0, equipment = 0, supplies = 0;
    public double loan = 0, mortgage = 0, ap = 0, value = 0;

    public Journal() {}

    public void addEntry(Transaction t) {
        journal.add(t);
    }

    public List<Transaction> getEntries() {
        return List.copyOf(journal);
    }

    public void printJournal() {
        Log.heading("Journal");
        Log.println(Log.CYAN, "| Date |          Accounts          |   Debits  |  Credits  |");
        Log.println("|      |                            |           |           |");
        for (Transaction t: journal) {
            if (t != null) {
                Log.println(t.printEntry());
                Log.println("|      |                            |           |           |");
            }
        }
    }

    public void printBalanceSheet() {
        calculateBalances();

        Log.heading("Balance Sheet");

        Log.println(Log.CYAN, "ASSETS");

        double sumCredits = 0, sumDebits = 0;
        double[] debits = {cash, ar, mi, supplies, building, land, equipment};
        String[] nameDebits = {"Cash", "Accounts Receivable", "Merchandise Inventory", "Supplies", "Building", "Land", "Equipment"};
        double[] credits = {ap, loan, mortgage};
        String[] nameCredits = {"Accounts Payable", "Bank Loan", "Mortgage"};

        for (int i = 0; i < 7; i++) {
            sumDebits += debits[i];
            if (debits[i] != 0) {
                Log.println(Text.padSpaces(nameDebits[i], 24, true) + "   " + Text.padSpaces(String.format("%.2f", debits[i]), 9, false));
            }
        }

        Log.println("                           _________ ");
        Log.println("Total Assets                         " + Text.padSpaces(String.format("%.2f", sumDebits), 9, false));
        Log.println(Log.CYAN, "LIABILITIES");

        for (int i = 0; i < 3; i++) {
            sumCredits += credits[i];
            if (credits[i] != 0) {
                Log.println(Text.padSpaces(nameCredits[i], 24, true) + "   " + Text.padSpaces(String.format("%.2f", credits[i]), 9, false));
            }
        }

        Log.println("                           _________ ");
        Log.println("Total Liabilities                    " + Text.padSpaces(String.format("%.2f", sumCredits), 9, false));
        Log.println(Log.CYAN, "OWNER'S EQUITY");
        Log.println("Your Name, Capital                   " + Text.padSpaces(String.format("%.2f", sumDebits - sumCredits), 9, false));
        Log.println("                                     _________");
        Log.println("Total Liabilities & Owner's Equity   " + Text.padSpaces(String.format("%.2f", sumDebits), 9, false));
    }


    public void calculateBalances() {
        mi = 0;
        cash = 0;
        ar = 0;
        building = 0;
        land = 0;
        equipment = 0;
        supplies = 0;
        loan = 0;
        mortgage = 0;
        ap = 0;

        String[] veg = {"cucumber", "carrot", "tomato", "potato", "white cabbage", "pumpkin", "wheat", "beet root", "beetroot", "sugar cane", "apple", "watermelon", "orange", "strawberry", "blueberry"};

        // 2. Loop through journal entries to compute totals
        for (Transaction t : journal) {
            if (t != null) {
                String debit = t.getDebit().toLowerCase();
                double value = t.getValue();

                for (String s : veg) {
                    if (s.equals(debit)) {
                        mi += value;
                    }
                }

                switch (debit) {
                    case "merchandise inventory" -> mi += value;
                    case "cash" -> cash += value;
                    case "accounts receivable" -> ar += value;
                    case "building" -> building += value;
                    case "land" -> land += value;
                    case "equipment" -> equipment += value;
                    case "supplies" -> supplies += value;

                    case "bank loan" -> loan -= value;
                    case "mortgage" -> mortgage -= value;
                    case "accounts payable" -> ap -= value;
                    default -> {}
                }

                // Selling Produce Reduces Merchandise Inventory
                String credit = t.getCredit().toLowerCase();
                for (String s : veg) {
                    if (s.equals(credit)) {
                        mi -= value;
                    }
                }

                switch (credit) {
                    case "bank loan" -> loan += value;
                    case "mortgage" -> mortgage += value;
                    case "accounts payable" -> ap += value;

                    case "merchandise inventory" -> mi -= value;
                    case "cash" -> cash -= value;
                    case "accounts receivable" -> ar -= value;
                    case "building" -> building -= value;
                    case "land" -> land -= value;
                    case "equipment" -> equipment -= value;
                    case "supplies" -> supplies -= value;
                    default -> {}
                }
            }
        }
    }


    public void printIncomeStatement() {
        // Income + COGS
        // Expense
        String debit,credit;
        double value;

        LinkedHashMap<String, Double> incomes = new LinkedHashMap<>();
        LinkedHashMap<String, Double> expenses = new LinkedHashMap<>();

        for (Transaction t: journal) {
            if (t != null) {
                debit = t.getDebit().toLowerCase();
                credit = t.getCredit().toLowerCase();
                value = t.getValue();

                if (debit.equals("c.o.g.s.") || debit.equals("cogs") || debit.equals("cost of goods sold") || debit.equals("c.o.g.s")) {
                    if (expenses.containsKey("cost of goods sold")) {
                        expenses.put("cost of goods sold", expenses.get("cost of goods sold")+value);
                    } else {
                        expenses.put("cost of goods sold", value);
                    }
                } else {
                    if (debit.contains("expense")) {
                        if (expenses.containsKey(debit)) {
                            expenses.put(debit, expenses.get(debit)+value);
                        } else {
                            expenses.put(debit, value);
                        }
                    }
                }


                if (credit.equals("fees earned")) {
                    if (incomes.containsKey("sales income")) {
                        incomes.put("sales income", incomes.get("sales income")+value);
                    } else {
                        incomes.put("sales income", value);
                    }
                } else {
                    if (credit.contains("income") || credit.contains("earned")) {
                        if (incomes.containsKey(credit)) {
                            incomes.put(credit, incomes.get(credit)+value);
                        } else {
                            incomes.put(credit, value);
                        }
                    }
                }
            }
        }

        double totalRev=0, totalExp=0;

        Log.heading("Income Statement");

        Log.println(Log.CYAN, "REVENUE");
        for (String s: incomes.keySet()) {
            totalRev += incomes.get(s);
            Log.println(Text.padSpaces(Text.capitalize(s), 24, true) + "   " + Text.padSpaces(String.format("%.2f", incomes.get(s)),9, false));
        }
        Log.println("                           _________ ");
        Log.println("Total Revenues                       "+Text.padSpaces(String.format("%.2f", totalRev), 9, false));

        Log.println();
        Log.println(Log.CYAN, "EXPENSE");
        for (String s: expenses.keySet()) {
            totalExp += expenses.get(s);
            Log.println(Text.padSpaces(Text.capitalize(s), 24, true) + "   " + Text.padSpaces(String.format("%.2f", expenses.get(s)),9, false));
        }
        Log.println("                           _________ ");
        Log.println("Total Expenses                       "+Text.padSpaces(String.format("%.2f", totalExp), 9, false));
        Log.println("                                     _________");

        double net = totalRev - totalExp;
        String label = net >= 0 ? "Net Income" : "Net Loss";
        Log.println(net >= 0 ? Log.LIGHT_GREEN : Log.LIGHT_RED, "%-37s%9.2f".formatted(label, net));
    }

    
}
