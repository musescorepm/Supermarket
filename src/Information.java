import tool.Console;
import tool.Log;


public class Information {
    private Journal journal;


    public Information(Journal j) {
        journal = j;
    }


    public Journal getJournal() {
        return journal;
    }


    public void setJournal(Journal journal) {
        this.journal = journal;
    }


    public void openMenu() {
        while (true) {
            Log.println();
            Log.heading("Information");
            Log.option(1, "Balance Sheet");
            Log.option(2, "Income Statement");
            Log.option(3, "View journal");
            Log.option(0, "Back");
            Log.println();

            Log.prompt("Enter your action: ");

            switch (Console.readChoice()) {
                case 1 -> journal.printBalanceSheet();
                case 2 -> journal.printIncomeStatement();
                case 3 -> journal.printJournal();
                case 0 -> { return; }
                default -> Log.error("Invalid choice");
            }
        }
    }
}


