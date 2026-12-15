import java.util.ArrayList;
import java.util.List;

public class Hiring {
    private final List<Employee> candidates = new ArrayList<>(List.of(
            new Employee("Andy", Employee.Type.CASHIER, 90, 2),
            new Employee("Andy2", Employee.Type.RESTOCKER, 95, 3),
            new Employee("Andy3", Employee.Type.CLEANER, 105, 4),
            new Employee("Andy6", Employee.Type.CASHIER, 135, 6),
            new Employee("Andy7", Employee.Type.RESTOCKER, 145, 6),
            new Employee("Andy8", Employee.Type.CLEANER, 155, 7),
            new Employee("Andy9", Employee.Type.SECURITY, 170, 8),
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

    public Employee fireEmployee(int employeeIndex) {
        Employee employee = employees.remove(employeeIndex);
        candidates.add(employee);
        return employee;
    }
}
