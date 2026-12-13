import java.awt.*;

final class ShelfRenderer {
    private static final int[] CENTERS = {200, 440, 675, 1157, 1392, 1632};
    private static final int PER_STACK = 4;
    private static final int SLOT_HEIGHT = 92;

    static void draw(Graphics2D scene, Art art, Supermarket market, int width, int height) {
        Graphics2D g = (Graphics2D) scene.create();
        g.scale((double) width / art.interior.getWidth(), (double) height / art.interior.getHeight());
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        for (int first = 0; first < market.countShelves(); first += PER_STACK) {
            int slots = Math.min(PER_STACK, market.countShelves() - first);
            int x = CENTERS[first / PER_STACK] - 54;
            drawStack(g, x, 130, slots);
            for (int i = 0; i < slots; i++)
                drawSlot(g, x + 8, 138 + i * SLOT_HEIGHT, art, market.getItem(first + i));
        }
        g.dispose();
    }

    private static void drawStack(Graphics2D g, int x, int y, int slots) {
        int h = slots * SLOT_HEIGHT + 12;

        // Shadow
        g.setColor(new Color(0x402F261C, true));
        g.fillRoundRect(x + 5, y + 14, 108, h, 22, 22);
        // Border
        g.setColor(GameUI.INK);
        g.fillRoundRect(x, y, 108, h + 8, 22, 22);
        // Outer
        g.setColor(GameUI.ACCENT);
        g.fillRoundRect(x + 3, y + 5, 102, h, 18, 18);
        // Inner
        g.setColor(new Color(0x96E5CA));
        g.fillRoundRect(x + 3, y + 3, 102, h - 6, 18, 18);
    }

    private static void drawSlot(Graphics2D g, int x, int y, Art art, Item item) {
        // Side
        g.setColor(new Color(0xBC9566));
        g.fillRoundRect(x, y, 92, 88, 14, 14);
        // Surface
        g.setColor(item.isEmpty() ? new Color(0xF4E1BD) : GameUI.CREAM);
        g.fillRoundRect(x + 2, y + 5, 88, 81, 12, 12);

        if (item.isEmpty()) {
            // Empty label
            g.setColor(GameUI.MUTED);
            g.setFont(GameUI.font(23));
            String label = "Empty";
            g.drawString(label, x + (92 - g.getFontMetrics().stringWidth(label)) / 2, y + 53);
        }
        else {
            // Item icon
            g.drawImage(art.item(item.getType()), x + 8, y + 7, 68, 68, null);

            // Item count
            g.setColor(GameUI.INK);
            g.fillRoundRect(x + 44, y + 49, 48, 39, 18, 18);
            g.setColor(Color.WHITE);
            g.setFont(GameUI.font(31));
            String count = Integer.toString(item.getAmount());
            g.drawString(count, x + 68 - g.getFontMetrics().stringWidth(count) / 2, y + 79);
        }
    }
}
