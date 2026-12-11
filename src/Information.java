import tool.Console;
import tool.Log;

public class Information {
    public Information() {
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
                case 1 -> Journal.printBalanceSheet();
                case 2 -> Journal.printIncomeStatement();
                case 3 -> Journal.printJournal();
                case 0 -> { return; }
                default -> Log.println("Invalid choice");
            }
        }
    }
}
