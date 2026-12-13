import javax.swing.*;
import java.awt.*;

public class HiringUI extends JPanel {
    private final Hiring hiring;

    private final DefaultListModel<Employee> listModel = new DefaultListModel<>();
    private final JList<Employee> names = new JList<>(listModel);

    private final JButton hiringTab = GameUI.button("Hiring", null, false, () -> showList(false));
    private final JButton hiredTab = GameUI.button("Hired", null, false, () -> showList(true));
    private final JButton action = GameUI.button("Hire", null, false, this::changeEmployment);
    private final JLabel type = GameUI.label("", 24);
    private final JLabel salary = GameUI.label("", 18);
    private final JLabel skill = GameUI.label("", 18);
    private final JLabel status = GameUI.label("", 16);
    private final JProgressBar level = new JProgressBar(0, 10);

    // Row in hiring list
    private class Row extends JPanel implements ListCellRenderer<Employee> {
        private final JLabel name = GameUI.label("", 18);

        Row() {
            super(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            add(name, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Employee> list, Employee employee,
                                                      int index, boolean selected, boolean focused) {
            setBackground(selected ? GameUI.SELECTED : Color.WHITE);
            name.setForeground(selected ? GameUI.INK : GameUI.MUTED);
            name.setText(employee.getName());
            return this;
        }
    }

    HiringUI(Hiring hiring) {
        super(new BorderLayout(18, 16));
        this.hiring = hiring;

        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        JPanel tabs = new JPanel(new GridLayout(1, 2, 12, 0));
        tabs.setOpaque(false);
        tabs.add(hiringTab);
        tabs.add(hiredTab);
        add(tabs, BorderLayout.NORTH);
        names.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        names.setFixedCellHeight(50);
        names.setFixedCellWidth(120);
        names.setCellRenderer(new Row());
        names.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting())
                openInfo();
        });
        JScrollPane rows = new JScrollPane(names);
        rows.setBorder(BorderFactory.createEmptyBorder());
        rows.setPreferredSize(new Dimension(160, 0));
        add(rows, BorderLayout.WEST);

        JPanel details = GameUI.card();
        level.setAlignmentX(LEFT_ALIGNMENT);
        level.setForeground(GameUI.GREEN);
        level.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));

        details.add(type);
        details.add(Box.createVerticalStrut(20));
        details.add(salary);
        details.add(Box.createVerticalStrut(20));
        details.add(skill);
        details.add(Box.createVerticalStrut(6));
        details.add(level);
        details.add(Box.createVerticalStrut(20));
        details.add(status);
        details.add(Box.createVerticalGlue());
        action.setAlignmentX(LEFT_ALIGNMENT);
        details.add(action);
        add(details, BorderLayout.CENTER);

        showList(false);
    }

    private void showList(boolean hired) {
        hiringTab.setSelected(!hired);
        hiredTab.setSelected(hired);
        action.setText(hired ? "Fire" : "Hire");
        action.setForeground(hired ? GameUI.DEBT : GameUI.INK);

        listModel.clear();
        listModel.addAll(hired ? hiring.getEmployees() : hiring.getCandidates());
        if (listModel.isEmpty())
            openInfo();
        else
            names.setSelectedIndex(0);
        names.ensureIndexIsVisible(0);
    }

    private void changeEmployment() {
        int index = names.getSelectedIndex();
        if (index < 0) return;

        boolean hired = hiredTab.isSelected();
        Employee person = hired ? hiring.fireEmployee(index) : hiring.hireCandidate(index);
        listModel.remove(index);
        if (!listModel.isEmpty())
            names.setSelectedIndex(Math.min(index, listModel.size() - 1));
        status.setText((hired ? "Fired " : "Hired ") + person.getName() + ".");
        status.setForeground(hired ? GameUI.DEBT : GameUI.ACCENT);
    }

    private void openInfo() {
        Employee person = names.getSelectedValue();
        action.setVisible(person != null);
        level.setVisible(person != null);
        status.setVisible(person != null);
        status.setText("");
        if (person == null) {
            type.setText(listModel.isEmpty()
                    ? (hiredTab.isSelected() ? "No employees yet" : "All candidates hired")
                    : "Select a person");
            salary.setText("");
            skill.setText("");
            return;
        }
        type.setText(person.getName() + "  ·  " + person.getType().getDisplayName());
        salary.setText("Salary: $%.2f".formatted(person.getSalary()));
        skill.setText("Skill: " + person.getSkillLevel() + "/10");
        level.setValue(person.getSkillLevel());
    }

    void open(Component parent, Art art) {
        Submenu.open(parent, "Hiring", art.hiring, this);
    }
}

