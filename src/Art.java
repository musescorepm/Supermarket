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

    private final BufferedImage icons = load("icons.png");
    public final ImageIcon messages = icon(0, 0);
    public final ImageIcon finance = icon(1, 0);
    public final ImageIcon hiring = icon(0, 1);
    public final ImageIcon leaf = icon(1, 1);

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
