import javax.swing.DefaultListModel;
import javax.swing.JList;

public class EmployeeUI {
    private final DefaultListModel<Employee> listModel = new DefaultListModel<>();
    private final JList<Employee> names = new JList<>(listModel);

    public EmployeeUI() {

    }
}
