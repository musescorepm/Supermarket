import java.util.ArrayList;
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
}
