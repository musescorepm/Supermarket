import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MessagesUI extends JPanel {
    private final Announcement inbox;

    public final DefaultListModel<Message> messages = new DefaultListModel<>();
    private final JList<Message> list = new JList<>(messages);
    private final JLabel unreadCount = GameUI.label("",16);
    private final JCheckBox unreadOnly = new JCheckBox("Unread only");

    private final JTextArea title = GameUI.textArea(GameUI.font(22));;
    private final JLabel info = GameUI.label("",18);
    private final JTextArea body = GameUI.textArea(GameUI.font(16).deriveFont(Font.PLAIN));

    // Row in message list
    private class Row extends JPanel implements ListCellRenderer<Message> {
        private final JLabel title = GameUI.label("", 15);
        private final JLabel info = GameUI.label("", 13);

        Row() {
            super(new GridLayout(2, 1));
            setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            info.setForeground(GameUI.MUTED);
            add(title);
            add(info);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Message> list, Message message,
                                                      int index, boolean selected, boolean focused) {
            setBackground(selected ? GameUI.SELECTED : Color.WHITE);
            title.setText((message.isUnread() ? "●  " : "") + message.getTitle());
            title.setForeground(message.isUnread() ? GameUI.ACCENT : GameUI.INK);
            title.setFont(GameUI.font(15).deriveFont(message.isUnread() ? Font.BOLD : Font.PLAIN));
            info.setText(message.getFrom() + "   ·   Day " + message.getDay());
            return this;
        }
    }

    MessagesUI(Announcement inbox) {
        super(new BorderLayout(18,16));
        this.inbox = inbox;

        setBorder(BorderFactory.createEmptyBorder(20,24,24,24));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        unreadOnly.setOpaque(false);
        unreadOnly.setFont(GameUI.font(15));
        unreadOnly.setForeground(GameUI.INK);
        unreadOnly.setIconTextGap(8);
        unreadOnly.addActionListener(event -> refresh());
        toolbar.add(unreadOnly, BorderLayout.EAST);
        toolbar.add(unreadCount, BorderLayout.WEST);
        add(toolbar, BorderLayout.NORTH);

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFixedCellHeight(64);
        list.setFixedCellWidth(256);
        list.setCellRenderer(new Row());
        list.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && !list.isSelectionEmpty())
                readMessage();
        });
        JScrollPane rows = new JScrollPane(list);
        rows.setBorder(BorderFactory.createEmptyBorder());
        rows.setPreferredSize(new Dimension(280, 0));
        add(rows, BorderLayout.WEST);

        JPanel details = GameUI.card();
        info.setForeground(GameUI.ACCENT);
        details.add(info);
        details.add(Box.createVerticalStrut(8));
        details.add(title);
        details.add(Box.createVerticalStrut(12));
        // Must bound the max size, otherwise it will extend to the bottom
        title.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setAlignmentX(LEFT_ALIGNMENT);
        details.add(scroll);
        add(details, BorderLayout.CENTER);
    }

    private List<Message> newestFirst() {
        var m = unreadOnly.isSelected() ? inbox.getUnreadMessages() : inbox.getMessages();
        return m.reversed();
    }

    private void readMessage() {
        Message message = list.getSelectedValue();
        info.setText("%s   ·   %s   ·   Day %d".formatted(message.getFrom(), message.getType(), message.getDay()));
        title.setText(message.getTitle());
        body.setText(message.getContext());
        if (unreadOnly.isSelected()) {
            int index = list.getSelectedIndex();
            list.clearSelection();
            messages.remove(index);
        } else {
            list.repaint();
        }
        message.setIsRead(true);
        updateUnreadCount();
    }

    private void updateUnreadCount() {
        int unread = inbox.countUnreadMessages();
        String text = unreadOnly.isSelected() && unread == 0 ? "No unread messages" : unread + " unread";
        unreadCount.setText(text);
    }

    private void refresh() {
        list.clearSelection();
        messages.clear();

        var ms = newestFirst();
        messages.addAll(ms);
        updateUnreadCount();

        info.setText("");
        body.setText("");

        if (messages.isEmpty()) {
            title.setText(unreadOnly.isSelected() ? "No new messages yet" : "No messages yet");
        }
        else {
            title.setText("Select a message");
            list.ensureIndexIsVisible(0);
        }
    }

    void open(Component parent, Art art) {
        refresh();
        Submenu.open(parent, "Messages", art.messages, this);
    }
}
