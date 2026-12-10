import java.util.LinkedHashMap;

public class Journal {
    private int entry = 0;
    private int size;
    private  Transaction[] journal;

    public Journal(int s) {
        size = s;
        journal = new Transaction[size];
    }

    public void addEntry(Transaction t) {
        if (entry >= size) {
            System.out.println("Out of items!");
        } else {
            journal[entry] = t;
            entry++;
        }
    }

    public void printJournal() {
        System.out.println("| Date |          Accounts          |   Debits  |  Credits  |");
        System.out.println("|      |                            |           |           |");
        for (Transaction t: journal) {
            if (t != null) {
                System.out.println(t.printEntry());
                System.out.println("|      |                            |           |           |");
            }
        }
    }

    public void printBalanceSheet() {
        String[] veg = {"cucumber", "carrot", "tomato", "potato", "white cabbage", "pumpkin", "wheat", "beet root", "beetroot", "sugar cane", "apple", "watermelon", "orange", "strawberry", "blueberry"};
        String debit, credit;
        double mi=0, cash=0, ar=0, building=0, land=0, equipment=0, supplies=0, loan=0, mortgage=0, ap=0, value;
        // Assets: Merchandise Inventory, Cash, Accounts Receivable, Building, Land, Equipment, Supplies
        // Liabilities: Bank Loan, Mortgage, Accounts Payable
        for (Transaction t: journal) {
            if (t != null) {
                debit = t.getDebit().toLowerCase();
                value = t.getValue();
                for (String s: veg) {
                    if (s.equals(debit)) {
                        mi += value;
                    }
                }
                switch (debit) {
                    case "cash" -> cash += value;
                    case "accounts receivable" -> ar += value;
                    case "building" -> building += value;
                    case "land" -> land += value;
                    case "equipment" -> equipment += value;
                    case "supplies" -> supplies += value;

                    case "bank loan" -> loan -= value;
                    case "mortgage" -> ar -= value;
                    case "accounts payable" -> building -= value;
                    default -> {}
                }

                credit = t.getCredit().toLowerCase();
                switch (credit) {
                    case "bank loan" -> loan += value;
                    case "mortgage" -> ar += value;
                    case "accounts payable" -> building += value;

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

        System.out.println("                Balance Sheet");

        System.out.println("ASSETS");

        double sumCredits=0, sumDebits=0;
        double[] debits = {cash, ar, mi, supplies, building, land, equipment};
        String[] nameDebits = {"Cash", "Accounts Receivable", "Merchandise Inventory", "Supplies", "Building", "Land", "Equipment"};
        double[] credits = {ap, loan, mortgage};
        String[] nameCredits = {"Accounts Payable", "Bank Loan", "Mortgage"};

        for (int i = 0; i < 7; i++) {
            sumDebits += debits[i];
            if (debits[i]!=0) {
                System.out.println(Text.padSpaces(nameDebits[i], 24, true) + "   " + Text.padSpaces(String.valueOf(debits[i]),9, false));
            }
        }

        System.out.println("                           _________ ");
        System.out.println("Total Assets                         "+Text.padSpaces(String.valueOf(sumDebits), 9, false));
        System.out.println("LIABILITIES");

        for (int i = 0; i < 3; i++) {
            sumCredits += credits[i];
            if (credits[i]!=0) {
                System.out.println(Text.padSpaces(nameCredits[i], 24, true) + "   " + Text.padSpaces(String.valueOf(credits[i]),9, false));
            }
        }

        System.out.println("                           _________ ");
        System.out.println("Total Liabilities                    "+Text.padSpaces(String.valueOf(sumCredits), 9, false));
        System.out.println("OWNER'S EQUITY");
        System.out.println("Your Name, Capital                   "+Text.padSpaces(String.valueOf(sumDebits-sumCredits), 9, false));
        System.out.println("                                     _________");
        System.out.println("Total Liabilities & Owner's Equity   "+Text.padSpaces(String.valueOf(sumDebits), 9, false));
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
                    if (incomes.containsKey(credit)) {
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

        System.out.println("                Income Statement");

        System.out.println("REVENUE");
        for (String s: incomes.keySet()) {
            totalRev += incomes.get(s);
            System.out.println(Text.padSpaces(Text.capitalize(s), 24, true) + "   " + Text.padSpaces(String.valueOf(incomes.get(s)),9, false));
        }
        System.out.println("                           _________ ");
        System.out.println("Total Revenues                       "+Text.padSpaces(String.valueOf(totalRev), 9, false));

        System.out.println("\nEXPENSE");
        for (String s: expenses.keySet()) {
            totalExp += expenses.get(s);
            System.out.println(Text.padSpaces(Text.capitalize(s), 24, true) + "   " + Text.padSpaces(String.valueOf(expenses.get(s)),9, false));
        }
        System.out.println("                           _________ ");
        System.out.println("Total Expenses                       "+Text.padSpaces(String.valueOf(totalExp), 9, false));
        System.out.println("                                     _________");

        if (totalRev >= totalExp) {
            System.out.print("Net Income                           ");
        } else {
            System.out.print("Net Loss                             ");
        }
        System.out.println(Text.padSpaces(String.valueOf(totalRev-totalExp), 9, false));

    }
}
