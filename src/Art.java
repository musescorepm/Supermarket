import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

public class Art {
    public final BufferedImage exterior = load("exterior.png");
    public final BufferedImage interior = load("interior.png");
    private final BufferedImage[][] customers = loadCustomers();

    private final BufferedImage icons = load("icons.png");
    public final ImageIcon messages = icon(0, 0);
    public final ImageIcon finance = icon(1, 0);
    public final ImageIcon hiring = icon(0, 1);
    public final ImageIcon leaf = icon(1, 1);

    public enum Direction { DOWN, LEFT, RIGHT, UP }
    public enum Pose { IDLE, STEP_A, STEP_B, CARRY_IDLE, CARRY_STEP_A, CARRY_STEP_B }

    public BufferedImage customer(Direction direction, Pose pose) {
        return customers[direction.ordinal()][pose.ordinal()];
    }

    private static BufferedImage[][] loadCustomers() {
        BufferedImage sheet = load("customer.png");
        // The artwork has uneven spacing. Keep the feet aligned across each walk cycle.
        int[] centers = {168, 424, 676, 887, 1132, 1377};
        int[] feet = {239, 487, 735, 985};
        int size = 240;
        BufferedImage[][] frames = new BufferedImage[feet.length][centers.length];
        for (Direction direction : Direction.values()) {
            int row = direction.ordinal();
            for (Pose pose : Pose.values()) {
                int col = pose.ordinal();
                BufferedImage frame = sheet.getSubimage(centers[col] - size / 2, feet[row] - 226, size, size);
                // These pairs were drawn with the same foot forward.
                if ((direction == Direction.DOWN && (pose == Pose.STEP_B || pose == Pose.CARRY_STEP_B))
                        || (direction == Direction.UP && pose == Pose.STEP_B)) {
                    BufferedImage flipped = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
                    var g = flipped.createGraphics();
                    g.drawImage(frame, size, 0, -size, size, null);
                    g.dispose();
                    frame = flipped;
                }
                frames[row][col] = frame;
            }
        }
        return frames;
    }

    private static BufferedImage load(String name) {
        try {
            var resource = Art.class.getResource("/art/" + name);
            if (resource != null) return ImageIO.read(resource);
            return ImageIO.read(Path.of("art", name).toFile());
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load art/" + name, e);
        }
    }

    private ImageIcon icon(int column, int row) {
        int size = icons.getWidth() / 2;
        BufferedImage tile = icons.getSubimage(column * size, row * size, size, size);
        return new ImageIcon(tile.getScaledInstance(48, 48, Image.SCALE_SMOOTH));
    }
}
