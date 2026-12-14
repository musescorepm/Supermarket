import java.util.ArrayList;
import java.util.List;

public class  Announcement {
    private List<Message> messages = new ArrayList<>();

    public Announcement() {}

    // NOTE: Try to make sure the time is in order
    public void addMessage(Message message) {
        messages.add(message);
    }

    public List<Message> getMessages() {
        return messages;
    }

    public List<Message> getUnreadMessages() {
        List<Message> unreadMessages = new ArrayList<>();
        for (Message message : messages) {
            if (message.isUnread())
                unreadMessages.add(message);
        }
        return unreadMessages;
    }

    public int countUnreadMessages() {
        int count = 0;
        for (Message message : messages) {
            if (message.isUnread()) count++;
        }
        return count;
    }
}
