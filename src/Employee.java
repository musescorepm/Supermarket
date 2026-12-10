public class Employee {
    private String name;
    private double salary;
    private int skillLevel;  // 1-10

    private Employee(String name, double salary, int skillLevel) {
        this.name = name;
        this.salary = salary;
        this.skillLevel = skillLevel;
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
