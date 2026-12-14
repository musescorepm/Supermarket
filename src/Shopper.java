import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import javax.swing.*;


public class Shopper extends JPanel {
    private static final Art.Pose[] CYCLE = {Art.Pose.STEP_A, Art.Pose.IDLE, Art.Pose.STEP_B, Art.Pose.IDLE};
    private static final int DX[] = {0,-1,1,0};
    private static final int DY[] = {1,0,0,-1};
    private static final Art.Direction[] DIRECTIONS = Art.Direction.values();

    private final Art art;
    private final Supermarket supermarket;
    private final ArrayList<double[]> shoppers = new ArrayList<>();

    private double[] nodes = {1, 3.7, 6.5, 9.5, 12.5, 15.5, 18.5, 20};
    private double[][] shelves = {{1.4, 3.1}, {4.2, 6.1}, {7.1, 8.9}, {13.1, 14.9}, {16, 17.7}, {18.9, 20.6}};
    private double[] shelvesY = {1.9, 3, 4.1, 5.2};

    public Shopper(Art art, Supermarket supermarket) {
        this.art = art;
        this.supermarket = supermarket;

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });

        new Timer(30, e ->{
            for (double[] shopper : shoppers ){ step(shopper); walkToShelf((int)(Math.random()*6),(int)(Math.random()*4),shopper);}
            repaint();
        }).start();
    }

    // The customer starts at 11,8.5, which is the door
    public void addShopper() {
        shoppers.add(new double[]{11, 8.5, 3, 0,
                                  0, 0, 0, 0, 0, 0});   // Index 0 refers the left-right position, index 1 refers to the up-down position, index 2 refers to its direction (up,left, right, down), index 3 refers to the frame it has walked
    } // index 4 is whether or not the shopper is walking to a shelf, 5 is the shelf targeted, 6 is which path is used (0.5 or 6.5), 7 and 8 are the shelf x and y coordinates, 9 is if the customer approaches the shelves from the right or left (0 left, 1 right)

    public boolean walk(double x, double y, double[] shopper) {
        if (Math.abs(x-shopper[0])<0.1 && Math.abs(y-shopper[1])<0.1) {
            return true;
        }
        if (Math.abs(x-shopper[0])>0.1) {
            if (x > shopper[0]) {
                shopper[2] = 2;
            } else {
                shopper[2] = 1;
            }
        } else {
            if (y > shopper[1]) {
                shopper[2] = 0;
            } else {
                shopper[2] = 3;
            }
        }
        return false;
    }

    public void walkToShelf(int shelfX, int shelfY, double[] shopper) {
        if (shelfX < 0 || shelfX >= shelves.length) {
            return;
        }
        if (shopper[4] == 0) {
            shopper[4] = 1;

            int right = 0; // true = right, false = left
            if ((shelves[shelfX][0] + shelves[shelfX][1]) / 2 < shopper[0]) {
                right = 1;
            }
            int node = shelfX;
            if (right == 1) node++;
            if (shelfX > 2) node++;

            shopper[5] = nodes[node];
            if (Math.abs(shopper[1]-0.5) < Math.abs(shopper[1]-6.5)) {
                shopper[6] = 1;
            } else {
                shopper[6] = 6.5;
            }
            if (right==1) {
                shopper[7] = shelves[shelfX][1];
            } else {
                shopper[7] = shelves[shelfX][0];
            }
            shopper[8] = shelvesY[shelfY];
            shopper[9] = right;
        }
        if (shopper[4] == 1) {
            if (walk(shopper[0], shopper[6], shopper)) {
                shopper[4] = 2;
            }
        } else if (shopper[4] == 2) {
            if (walk(shopper[5], shopper[6], shopper)) {
                shopper[4] = 3;
            }
        } else if (shopper[4] == 3) {
            if (walk(shopper[7], shopper[8], shopper)) {
                shopper[4] = 0;
                shopper[2] = 2-shopper[9];
            }
        }
    }


        // The amount of tiles the customers walk each time, changes direction when too close to the wall
    public void step(double[] shopper) {
        int d = (int) shopper[2];
        shopper[0] += DX[d] * 0.05;
        shopper[1] += DY[d] * 0.05;
        shopper[3]++;

        boolean hitWall = shopper[0] < 0.5 || shopper[0] > 21.5 || (shopper[1] > 7.5 && d == 0) || shopper[1] < 1;

        boolean inShelf = false;
        for (double[] l : shelves) {
            if (shopper[1] > 1.1 && shopper[1] < 6) {
                if (shopper[0]>l[0] && shopper[0]<l[1]) {
                    inShelf = true;
                    break;
                }
            }
        }

        if (hitWall || (shopper[1] < 7.8 && Math.random() < 0.01 && (shopper[4] == 0))) {
            shopper[0] = Math.clamp(shopper[0], 0.5, 21.5);
            shopper[1] = Math.max(shopper[1], 1);
            shopper[2] = (int) (Math.random() * 4);
        }
        if (inShelf && !hitWall) {
            shopper[0] -= DX[d] * 0.05;
            shopper[1] -= DY[d] * 0.05;
            switch ((int) shopper[2]) {
                case 0 -> shopper[2] = 1;
                case 1 -> shopper[2] = 0;
                case 2 -> shopper[2] = 3;
                case 3 -> shopper[2] = 2;
                default -> {}
            }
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

    private void handleMouseClick(int x, int y) {
        int stack = ShelfRenderer.PER_STACK;
        double col = (double) x * art.interior.getWidth() / getWidth();
        double row = (double) y * art.interior.getHeight() / getHeight();

        for (int first = 0; first <= supermarket.countShelves(); first += stack) {
            int slots = Math.min(stack, supermarket.countShelves() + 1 - first);
            int startX = ShelfRenderer.CENTERS[first / stack] - 54;
            int startY = 130, width = 108;
            int height = slots * ShelfRenderer.SLOT_HEIGHT;
            if (startX <= x && x < startY + width && startY <= y && y < startY + height) {
                int idx = first * stack + (y - startY) / height;
                if (idx < supermarket.countShelves()) {
                    System.out.println("New shelf!");
                }
                else {
                    System.out.println("Shelf %d".formatted(idx));
                }
            }
        }
    }
}




