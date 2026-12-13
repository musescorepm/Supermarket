import javax.swing.*;
import java.awt.*;
import java.util.List;

public class HiringUI extends JPanel {
    HiringUI(Hiring hiring) {
        super(new BorderLayout(24, 14));

        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));
        add(GameUI.label("Available candidates", 20), BorderLayout.NORTH);

        // Use DefaultListModel so we can remove candidates when hired
        DefaultListModel<String> listModel = new DefaultListModel<>();
        hiring.getCandidates().forEach(c -> listModel.addElement(c.getName()));

        JList<String> names = new JList<>(listModel);
        names.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        names.setFont(GameUI.font(16));
        names.setFixedCellHeight(34);
        names.setFixedCellWidth(180);
        names.setSelectionBackground(GameUI.GREEN);
        names.setSelectionForeground(GameUI.INK);
        add(new JScrollPane(names), BorderLayout.WEST);

        JPanel details = GameUI.card();
        JLabel role = GameUI.label("No candidates left", 24);
        JLabel salary = GameUI.label("", 17);
        JLabel skill = GameUI.label("", 17);
        JLabel status = GameUI.label("", 15);
        status.setAlignmentX(LEFT_ALIGNMENT);

        JProgressBar level = new JProgressBar(0, 10);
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

            // 2. Remove candadate from the visual JList so you can't hire the same employee twice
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

    void open(Component parent, Art art) {
        Submenu.open(parent, "Hiring", art.hiring, this);
    }
}

