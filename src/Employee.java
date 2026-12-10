import java.util.Objects;

public class Employee {
    public enum Type {
        CASHIER("Cashier"),
        SECURITY("Security"),
        RESTOCKER("Restocker"),
        CLEANER("Cleaner"),
        FARMER("Farmer");

        private final String displayName;

        Type(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private final Type type;
    private String name;
    private double salary;
    private int skillLevel;  // 1-10

    public Employee(String name, Type type, double salary, int skillLevel) {
        this.name = name;
        this.type = Objects.requireNonNull(type, "type");
        this.salary = salary;
        this.skillLevel = skillLevel;
    }

    public Type getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public int getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(int skillLevel) {
        this.skillLevel = skillLevel;
    }
}
