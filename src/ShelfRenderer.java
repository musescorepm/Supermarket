import java.awt.*;

final class ShelfRenderer {
    private static final int[] RACK_CENTER_X = {200, 440, 675, 1157, 1392, 1632};
    private static final int RACK_TOP = 130;
    private static final int RACK_PADDING = 8;
    private static final int SLOTS_PER_RACK = 4;

    private static final int SLOT_WIDTH = 92;
    private static final int SLOT_HEIGHT = 88;
    private static final int SLOT_GAP = 4;
    private static final int RACK_WIDTH = SLOT_WIDTH + 2 * RACK_PADDING;

    static Rectangle getSlotBounds(int index) {
        int rack = index / SLOTS_PER_RACK;
        int row = index % SLOTS_PER_RACK;
        int x = RACK_CENTER_X[rack] - SLOT_WIDTH / 2;
        int y = RACK_TOP + RACK_PADDING + row * (SLOT_HEIGHT + SLOT_GAP);
        return new Rectangle(x, y, SLOT_WIDTH, SLOT_HEIGHT);
    }

    static void draw(Graphics2D scene, Art art, Supermarket market, int width, int height) {
        Graphics2D g = (Graphics2D) scene.create();
        g.scale((double) width / art.interior.getWidth(), (double) height / art.interior.getHeight());
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int owned = market.countShelves();
        int visible = Math.min(Supermarket.MAX_SHELVES, owned + 1);

        for (int first = 0; first < visible; first += SLOTS_PER_RACK) {
            int slots = Math.min(SLOTS_PER_RACK, visible - first);
            int rack = first / SLOTS_PER_RACK;
            drawRack(g, RACK_CENTER_X[rack] - RACK_WIDTH / 2, RACK_TOP, slots);
            for (int index = first; index < first + slots; index++) {
                Rectangle bounds = getSlotBounds(index);
                if (index < owned) {
                    drawSlot(g, bounds, art, market.getItem(index));
                }
                else {
                    drawNewSlot(g, bounds);
                }
            }
        }
        g.dispose();
    }

    private static void drawRack(Graphics2D g, int x, int y, int slots) {
        int h = 2 * RACK_PADDING + slots * SLOT_HEIGHT + (slots - 1) * SLOT_GAP;

        // Shadow
        g.setColor(new Color(0x402F261C, true));
        g.fillRoundRect(x + 5, y + 14, RACK_WIDTH, h, 22, 22);
        // Border
        g.setColor(GameUI.INK);
        g.fillRoundRect(x, y, RACK_WIDTH, h + 8, 22, 22);
        // Outer
        g.setColor(GameUI.ACCENT);
        g.fillRoundRect(x + 3, y + 5, RACK_WIDTH - 6, h, 18, 18);
        // Inner
        g.setColor(new Color(0x96E5CA));
        g.fillRoundRect(x + 3, y + 3, RACK_WIDTH - 6, h - 6, 18, 18);
    }

    private static void drawSlot(Graphics2D g, Rectangle slot, Art art, Item item) {
        int x = slot.x;
        int y = slot.y;
        // Side
        g.setColor(new Color(0xBC9566));
        g.fillRoundRect(x, y, slot.width, slot.height, 14, 14);
        // Surface
        g.setColor(item.isEmpty() ? new Color(0xF4E1BD) : GameUI.CREAM);
        g.fillRoundRect(x + 2, y + 5, slot.width - 4, slot.height - 7, 12, 12);

        if (item.isEmpty()) {
            // Empty label
            g.setColor(GameUI.MUTED);
            g.setFont(GameUI.font(23));
            String label = "Empty";
            g.drawString(label, x + (slot.width - g.getFontMetrics().stringWidth(label)) / 2, y + 53);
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

    private static void drawNewSlot(Graphics2D g, Rectangle slot) {
        int x = slot.x;
        int y = slot.y;

        // Back
        g.setColor(GameUI.SELECTED);
        g.fillRoundRect(slot.x, slot.y, slot.width, slot.height, 14, 14);

        // Plus
        Graphics2D gc = (Graphics2D) g.create();
        int centerX = (int) slot.getCenterX();
        int centerY = (int) slot.getCenterY();
        gc.setColor(GameUI.ACCENT);
        gc.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        gc.drawLine(centerX - 18, centerY, centerX + 18, centerY);
        gc.drawLine(centerX, centerY - 18, centerX, centerY + 18);
    }
}
