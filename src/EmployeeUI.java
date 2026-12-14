import javax.swing.DefaultListModel;
import javax.swing.JList;

public class EmployeeUI {
    private final DefaultListModel<Employee> listModel = new DefaultListModel<>();
    private final JList<Employee> names = new JList<>(listModel);

    int[] DX;
    int[] DY;
    double[] employeeW;

    public EmployeeUI() {
        int d = (int) employeeW[2];
        double[][] shelves = {{1.5, 3.1}, {4.2, 6.1}, {7.1, 8.9}, {13.1, 14.9}, {16, 17.7}, {18.9, 20.6}};
        employeeW[0] += DX[d] * 0.05;
        employeeW[1] += DY[d] * 0.05;
        employeeW[3]++;

        boolean hitWall = employeeW[0] < 0.5 || employeeW[0] > 21.5 || (employeeW[1] > 7.5 && d == 0) || employeeW[1] < 1;

        boolean inShelf = false;
        for (double[] l : shelves) {
            if (employeeW[1] > 1 && employeeW[1] < 6) {
                if (employeeW[0]>l[0] && employeeW[0]<l[1]) {
                    inShelf = true;
                    break;
                }
            }
        }

        if (hitWall || employeeW[1] < 7.8 && Math.random() < 0.01) {
            employeeW[0] = Math.clamp(employeeW[0], 0.5, 21.5);
            employeeW[1] = Math.max(employeeW[1], 1);
            employeeW[2] = (int) (Math.random() * 4);
        }
        if (inShelf & !hitWall) {
            employeeW[0] -= DX[d] * 0.05;
            employeeW[1] -= DY[d] * 0.05;
            switch ((int) employeeW[2]) {
                case 0 -> employeeW[2] = 1;
                case 1 -> employeeW[2] = 0;
                case 2 -> employeeW[2] = 3;
                case 3 -> employeeW[2] = 2;
                default -> {}
            }
        }
    }
}
