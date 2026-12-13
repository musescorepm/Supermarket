import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;


public class Shopper extends JPanel {

    private static final Art.Pose[] CYCLE = {Art.Pose.STEP_A, Art.Pose.IDLE, Art.Pose.STEP_B, Art.Pose.IDLE};
    private static final int DX[] = {0,-1,1,0};
    private static final int DY[] = {1,0,0,-1};
    private static final Art.Direction[] DIRECTIONS = Art.Direction.values();

    private final Art art;
    private final Supermarket supermarket;
    private final ArrayList<double[]> shoppers = new ArrayList<>();

    public Shopper(Art art, Supermarket supermarket) {
        this.art = art;
        this.supermarket = supermarket;

        new Timer(30, e ->{
            for (double[] shopper : shoppers ) step(shopper);
            repaint();
        }).start();
    }
    // The customer starts at 11,8.5, which is the door
    public void addShopper() {
        shoppers.add(new double[]{11, 8.5, 3, 0});   // Index 0 refers the left-right position, index 1 refers to the up-down position, index 2 refers to its direction (up,down.left,right), index 3 refers to the frame it has walked
    }

    // The amount of tiles the customers walk each time, changes direction when too close to the wall
    public void step(double[] shopper) {
        int d = (int) shopper[2];
        shopper[0] += DX[d] * 0.05;
        shopper[1] += DY[d] * 0.05;
        shopper[3]++;

        boolean hitWall = shopper[0] < 0.5 || shopper[0] > 21.5 || (shopper[1] > 7.5 && d == 0) || shopper[1] < 1;
        if (hitWall || shopper[1] < 7.8 && Math.random() < 0.01) {
            shopper[0] = Math.clamp(shopper[0], 0.5, 21.5);
            shopper[1] = Math.max(shopper[1], 1);
            shopper[2] = (int) (Math.random() * 4);

        }
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D scene = (Graphics2D) g;
        scene.drawImage(art.interior, 0,0,getWidth(), getHeight(), null);
        ShelfRenderer.draw(scene,art,supermarket,getWidth(),getHeight());

        for (double[] shopper : shoppers) {
            BufferedImage sprite = art.customer(DIRECTIONS[(int) shopper[2]], CYCLE[(int) shopper[3] / 8 % 4]);
            drawSprite(scene, sprite,shopper[0],shopper[1]);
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



