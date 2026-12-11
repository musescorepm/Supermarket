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
            Log.println("Information");
            Log.println("1. Balance Sheet");
            Log.println("2. Income Statement");
            Log.println("3. View journal");
            Log.println("0. Back");
            Log.println();


            Log.print("Enter your action: ");


            switch (Console.readChoice()) {
                case 1 -> journal.printBalanceSheet();
                case 2 -> journal.printIncomeStatement();
                case 3 -> journal.printJournal();
                case 0 -> { return; }
                default -> Log.println("Invalid choice");
            }
        }
    }
}


