import java.util.ArrayList;
import java.util.List;
import tool.Console;
import tool.Log;

public class Hiring {
    private final List<Employee> candidates = new ArrayList<>(List.of(
            new Employee("Andy", Employee.Type.CASHIER, 90, 2),
            new Employee("Andy2", Employee.Type.RESTOCKER, 95, 3),
            new Employee("Andy3", Employee.Type.CLEANER, 105, 4),
            new Employee("Andy4", Employee.Type.SECURITY, 115, 4),
            new Employee("Andy5", Employee.Type.FARMER, 125, 5),
            new Employee("Andy6", Employee.Type.CASHIER, 135, 6),
            new Employee("Andy7", Employee.Type.RESTOCKER, 145, 6),
            new Employee("Andy8", Employee.Type.CLEANER, 155, 7),
            new Employee("Andy9", Employee.Type.SECURITY, 170, 8),
            new Employee("David", Employee.Type.FARMER, 185, 8),
            new Employee("George", Employee.Type.RESTOCKER, 200, 9),
            new Employee("Tim", Employee.Type.CASHIER, 225, 10)
    ));

    private final List<Employee> employees = new ArrayList<>();

    public List<Employee> getCandidates() {
        return List.copyOf(candidates);
    }

    public List<Employee> getEmployees() {
        return List.copyOf(employees);
    }

    public Employee hireCandidate(int candidateIndex) {
        Employee employee = candidates.remove(candidateIndex);
        employees.add(employee);
        return employee;
    }

    public void openMenu() {
        while (true) {
            Log.println();
            Log.println(Log.CYAN, "=== Hiring ===");
            Log.println(Log.LIGHT_BLUE, "1. Hire people");
            Log.println(Log.LIGHT_BLUE, "2. List employees");
            Log.println(Log.LIGHT_GRAY, "0. Back");
            Log.println();

            Log.print(Log.CYAN, "Enter your action: ");

            switch (Console.readChoice()) {
                case 1 -> hirePeople();
                case 2 -> {
                    Log.println(Log.CYAN, "--- Employees ---");
                    listPeople(employees, "No employees yet.");
                }
                case 0 -> { return; }
                default -> Log.println(Log.LIGHT_RED, "Invalid choice");
            }
        }
    }

    private void hirePeople() {
        Log.println(Log.CYAN, "--- Available candidates ---");
        listPeople(candidates, "No candidates available.");
        if (candidates.isEmpty()) {
            return;
        }
        Log.println(Log.LIGHT_GRAY, "0. Back");
        Log.println();

        Log.print(Log.LIGHT_YELLOW, "Select a candidate to hire: ");

        int choice = Console.readChoice();
        if (choice == 0) {
            return;
        }
        if (choice < 1 || choice > candidates.size()) {
            Log.println(Log.LIGHT_RED, "Invalid candidate");
            return;
        }

        Employee employee = hireCandidate(choice - 1);
        Log.green("Hired " + employee.getName() + ".");
    }

    private void listPeople(List<Employee> people, String emptyMessage) {
        if (people.isEmpty()) {
            Log.println(Log.LIGHT_RED, emptyMessage);
            return;
        }

        int number = 1;
        for (Employee person : people) {
            String row = String.format("%d. %s | %s | Salary: $%.2f | Skill: %d/10",
                    number++, person.getName(), person.getType().getDisplayName(),
                    person.getSalary(), person.getSkillLevel());

            if (person.getSkillLevel() >= 8) {
                Log.println(Log.LIGHT_GREEN, row);
            } else if (person.getSkillLevel() >= 5) {
                Log.println(Log.LIGHT_YELLOW, row);
            } else {
                Log.println(Log.LIGHT_BLUE, row);
            }
        }
    }
}