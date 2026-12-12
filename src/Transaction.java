import tool.Text;

public class Transaction {
    private String debit;
    private String credit;
    private double size;
    private int date;
    private boolean type;

    public Transaction(String debit, String credit, double size, int date) { // false = asset, true = income
        this.debit = debit;
        this.credit = credit;
        this.size = size;
        this.date = date;
    }

    public String getDebit() {
        return debit;
    }
    public String getCredit() {
        return credit;
    }
    public double getValue() {
        return size;
    }
    public int getDate() {
        return date;
    }
    public boolean getType() {
        return type;
    }

    public String printEntry() {
        String out = "| ";
        out += Text.padSpaces(String.valueOf(date), 4, false) + " | ";
        out += Text.padSpaces(debit, 26, true) + " | ";
        out += Text.padSpaces(String.format("%.2f", size), 9, false) + " |           |\n";
        out += "|      | ";
        out += "    " + Text.padSpaces(credit, 22, true) + " |           | ";
        out += Text.padSpaces(String.format("%.2f", size), 9, false) + " | ";
        return out;
    }


}
