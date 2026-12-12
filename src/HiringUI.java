import javax.swing.*;
import java.awt.*;

/*
Here is a demonstration of submenu UI
- Use the current class as a JPanel
GameUI contains colors, and useful methods to create components
See the example below
*/

public class HiringUI extends JPanel {
    HiringUI(Hiring hiring) {
        super(new BorderLayout(24, 14));

        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));
        add(GameUI.label("Available candidates", 20), BorderLayout.NORTH);

        var candidates = hiring.getCandidates();
        JList<String> names = new JList<>(candidates.stream().map(Employee::getName).toArray(String[]::new));
        names.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        names.setFont(GameUI.font(16));
        names.setFixedCellHeight(34);
        names.setFixedCellWidth(180);
        names.setSelectionBackground(GameUI.GREEN);
        names.setSelectionForeground(GameUI.INK);
        add(new JScrollPane(names), BorderLayout.WEST);

        // Center preview
        JPanel details = GameUI.card();
        JLabel role = GameUI.label("", 24);
        JLabel salary = GameUI.label("", 17);
        JLabel skill = GameUI.label("", 17);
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
        add(details, BorderLayout.CENTER);

        names.addListSelectionListener(event -> {
            if (event.getValueIsAdjusting() || names.isSelectionEmpty()) return;
            Employee person = candidates.get(names.getSelectedIndex());
            role.setText(person.getType().getDisplayName());
            salary.setText("Salary: $%.2f".formatted(person.getSalary()));
            skill.setText("Skill: " + person.getSkillLevel() + "/10");
            level.setValue(person.getSkillLevel());
        });
        if (!candidates.isEmpty())
            names.setSelectedIndex(0);
    }

    void open(Component parent, Art art) {
        Submenu.open(parent, "Hiring", art.hiring, this);
    }
}
