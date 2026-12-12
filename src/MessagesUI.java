import javax.swing.JPanel;
import java.awt.Component;

public class MessagesUI extends JPanel {
    MessagesUI(Announcement inbox) {

    }

    void open(Component parent, Art art) {
        Submenu.open(parent, "Messages", art.messages, this);
    }
}
