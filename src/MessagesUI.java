import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MessagesUI extends JPanel {

    private Announcement inbox;
    public final DefaultListModel<String> titles = new DefaultListModel<>();
    private final JList<String> list = new JList<>(titles);

    private final JLabel title = GameUI.label("",22);
    private final JLabel info = GameUI.label("",22);
    private final JTextArea body = new JTextArea();

    MessagesUI(Announcement inbox) {
        super(new BorderLayout(24,14));
        this.inbox = inbox;

        setBorder(BorderFactory.createEmptyBorder(20,24,24,24));
        add(GameUI.label("Announcements", 20), BorderLayout.NORTH);

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFont(GameUI.font(15));
        list.setFixedCellHeight(34);
        list.setFixedCellWidth(220);
        list.setSelectionBackground(GameUI.GREEN);
        list.setSelectionForeground(GameUI.INK);
        add(new JScrollPane(list), BorderLayout.WEST);

        JPanel details = GameUI.card();
        body.setFont(GameUI.font(15));
        body.setEditable(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setOpaque(false);
        body.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.add(title);
        details.add(info);
        details.add(body);
        details.add(Box.createVerticalStrut(8));
        details.add(Box.createHorizontalStrut(16));
        add(details, BorderLayout.CENTER);

        list.addListSelectionListener(event -> {
            if (event.getValueIsAdjusting() || list.isSelectionEmpty()) return;
            Message m = newestFirst().get(list.getSelectedIndex());
            title.setText(m.getTitle());
            info.setText("Day " + m.getDay() + "|" + "From " + m.getFrom() + " | " + m.getType());
            body.setText(m.getContext());
            m.setIsRead(true);
        });

    }
    private List<Message> newestFirst() {
        return inbox.getMessages().reversed();
    }

    private void refresh() {
        titles.clear();
        for (Message m : newestFirst()) {
            String dot;
           if (m.isUnread()) {
               dot = "●";
           } else {
               dot = "  ";
           }
           titles.addElement(dot + m.getTitle());
        }
        if (titles.isEmpty()) {
            title.setText("No messages yet");
        } else {
            title.setText("");
        }
        info.setText("");
        body.setText("");

        if (!titles.isEmpty()) {
            list.setSelectedIndex(0);
        }
    }

    void open(Component parent, Art art) {
        refresh();
        Submenu.open(parent, "Messages", art.messages, this);
    }
}
