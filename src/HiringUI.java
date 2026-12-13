import javax.swing.*;
import java.awt.*;
import java.util.List;

public class HiringUI extends JPanel {
    private final Hiring hiring;

    private final DefaultListModel<Employee> listModel = new DefaultListModel<>();
    private final JList<Employee> names = new JList<>(listModel);

    private final JPanel details = GameUI.card();
    private final JLabel role = GameUI.label("No candidates left", 24);
    private final JLabel salary = GameUI.label("", 17);
    private final JLabel skill = GameUI.label("", 17);
    private final JLabel status = GameUI.label("", 15);
    private final JProgressBar level = new JProgressBar(0, 10);

    // Row in hiring list
    private class Row extends JPanel implements ListCellRenderer<Employee> {
        private final JLabel name = GameUI.label("", 18);

        Row() {
            super(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            name.setForeground(GameUI.MUTED);
            add(name, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Employee> list, Employee employee,
                                                      int index, boolean selected, boolean focused) {
            setBackground(selected ? GameUI.SELECTED : Color.WHITE);
            name.setText(employee.getName());
            return this;
        }
    }

    HiringUI(Hiring hiring) {
        super(new BorderLayout(18, 16));
        this.hiring = hiring;

        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        // Use DefaultListModel so we can remove candidates when hired
        listModel.addAll(hiring.getCandidates());

        names.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        names.setFixedCellHeight(50);
        names.setFixedCellWidth(120);
        names.setCellRenderer(new Row());
        names.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && !names.isSelectionEmpty())
                openInfo();
        });
        JScrollPane rows = new JScrollPane(names);
        rows.setBorder(BorderFactory.createEmptyBorder());
        rows.setPreferredSize(new Dimension(160, 0));
        add(rows, BorderLayout.WEST);

        status.setAlignmentX(LEFT_ALIGNMENT);

        level.setAlignmentX(LEFT_ALIGNMENT);
        level.setForeground(GameUI.GREEN);
        level.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));

        details.add(role);
        details.add(Box.createVerticalStrut(20));
        details.add(salary);
        details.add(Box.createVerticalStrut(20));
        details.add(skill);
        details.add(Box.createVerticalStrut(6));
        details.add(level);
        details.add(Box.createVerticalStrut(20));
        details.add(status);
        add(details, BorderLayout.CENTER);

        // Bottom buttons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttons.setOpaque(false);

        JButton hireBtn = GameUI.button("Hire Candidate", null, true, () -> {
            int index = names.getSelectedIndex();
            if (index < 0) {
                return;
            }

            Employee hired = hiring.hireCandidate(index); // Hire an employee

            // 2. Remove candidate from the visual JList so you can't hire the same employee twice
            listModel.remove(index);

            // 3. Select the next available candidate
            if (!listModel.isEmpty()) {
                names.setSelectedIndex(Math.min(index, listModel.size() - 1));
                status.setText("Hired " + hired.getName() + "!");
            } else {
                role.setText("All candidates hired!");
                salary.setText("");
                skill.setText("");
                level.setValue(0);
                status.setText("Hired " + hired.getName() + "!");
            }
        });

        JButton listEmployee = GameUI.button("List Employees", null, false, () -> {
            details.removeAll();

            List<Employee> employment = hiring.getEmployees();

            if (employment.isEmpty()) {
                details.add(GameUI.label("No employees yet.", 18));
            } else {
                details.add(GameUI.label("Current Staff:", 22));
                details.add(Box.createVerticalStrut(12));
                for (Employee emp : employment) {
                    details.add(GameUI.label(emp.getName() + " - " + emp.getType().getDisplayName(), 16));
                    details.add(Box.createVerticalStrut(8));
                }
            }

            details.revalidate();
            details.repaint();
        });

        JButton Hire = GameUI.button("List of Candadates", null, false, () -> {
            details.removeAll();
                                        // RETURNS BACK TO THE HIRING MENU, WHERE IT LISTS ALL OF THE CANDADATES SKILL, SALARY, AND EVERYTHING.
            details.add(role);
            details.add(Box.createVerticalStrut(20));
            details.add(salary);
            details.add(Box.createVerticalStrut(20));
            details.add(skill);
            details.add(Box.createVerticalStrut(6));
            details.add(level);
            details.add(Box.createVerticalStrut(20));
            details.add(status);
            add(details, BorderLayout.CENTER);

            details.revalidate();
            details.repaint();
        });

        buttons.add(Hire);
        buttons.add(hireBtn);
        buttons.add(listEmployee);
        add(buttons, BorderLayout.SOUTH);

        names.addListSelectionListener(event -> {
            if (event.getValueIsAdjusting() || names.isSelectionEmpty()) return;
            // Fetch fresh list from hiring since a candadate has been hired
            Employee person = hiring.getCandidates().get(names.getSelectedIndex());
            role.setText(person.getType().getDisplayName());
            salary.setText("Salary: $%.2f".formatted(person.getSalary()));
            skill.setText("Skill: " + person.getSkillLevel() + "/10");
            level.setValue(person.getSkillLevel());
            status.setText("");
        });

        if (!listModel.isEmpty())
            names.setSelectedIndex(0);
    }

    void openInfo() {
        Employee person = hiring.getCandidates().get(names.getSelectedIndex());
        role.setText(person.getType().getDisplayName());
        salary.setText("Salary: $%.2f".formatted(person.getSalary()));
        skill.setText("Skill: " + person.getSkillLevel() + "/10");
        level.setValue(person.getSkillLevel());
        status.setText("");
    }

    void open(Component parent, Art art) {
        Submenu.open(parent, "Hiring", art.hiring, this);
    }
}

