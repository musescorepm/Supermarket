import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class EmployeeUI extends JPanel {
    private static final Art.Pose[] CYCLE = {Art.Pose.STEP_A, Art.Pose.IDLE, Art.Pose.STEP_B, Art.Pose.IDLE};
    private static final int DX[] = {0, -1, 1, 0};
    private static final int DY[] = {1, 0, 0, -1};
    private static final Art.Direction[] DIRECTIONS = Art.Direction.values();

    private final Art art;
    private final Supermarket supermarket;
    private final ArrayList<double[]> employees = new ArrayList<>();

    public EmployeeUI(Art art, Supermarket supermarket) {
        this.art = art;
        this.supermarket = supermarket;

        setOpaque(false);

        GameUI.animate(this, e -> {
            for (double[] employee: employees ) step(employee);
            repaint();
        });
    }
    public void step(double[] employee) {
        int d = (int) employee[2];
        double[][] shelves = {{1.5, 3.1}, {4.2, 6.1}, {7.1, 8.9}, {13.1, 14.9}, {16, 17.7}, {18.9, 20.6}};
        employee[0] += DX[d] * 0.05;
        employee[1] += DY[d] * 0.05;
        employee[3]++;

        boolean hitWall = employee[0] < 0.5 || employee[0] > 21.5 || (employee[1] > 7.5 && d == 0) || employee[1] < 1;

        boolean inShelf = false;
        for (double[] l : shelves) {
            if (employee[1] > 1 && employee[1] < 6) {
                if (employee[0]>l[0] && employee[0]<l[1]) {
                    inShelf = true;
                    break;
                }
            }
        }

        if (hitWall || employee[1] < 7.8 && Math.random() < 0.01) {
            employee[0] = Math.clamp(employee[0], 0.5, 21.5);
            employee[1] = Math.max(employee[1], 1);
            employee[2] = (int) (Math.random() * 4);
        }
        if (inShelf & !hitWall) {
            employee[0] -= DX[d] * 0.05;
            employee[1] -= DY[d] * 0.05;
            switch ((int) employee[2]) {
                case 0 -> employee[2] = 1;
                case 1 -> employee[2] = 0;
                case 2 -> employee[2] = 3;
                case 3 -> employee[2] = 2;
                default -> {}
            }
        }
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D scene = (Graphics2D) g;

        for (double[] employee : employees) {
            BufferedImage sprite = art.customer(DIRECTIONS[(int) employee[2]], CYCLE[(int) employee[3] / 8 % 4]);
            drawSprite(scene, sprite,employee[0],employee[1]);
        }
    }
    private void drawSprite(Graphics2D scene, BufferedImage sprite, double column, double row) {
        double sx = (double) getWidth() / art.interior.getWidth();
        double sy = (double) getHeight() / art.interior.getHeight();
        int x = (int) Math.round((25 + column * 81) * sx);
        int y = (int) Math.round((38 + row * 83) * sy);
        int height = (int) Math.round(100 * Math.min(sx, sy));
        int width = height * sprite.getWidth() / sprite.getHeight();
        scene.drawImage(sprite, x - width / 2, y - height, width, height, null);
    }
}


