import tool.Console;
import tool.Log;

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
    
    public void openMenu() {
        while (true) {
            Log.println();
            Log.heading("Announcements");

            int unreadMessages = countUnreadMessages();
            if (unreadMessages > 0) {
                Log.println(Log.LIGHT_YELLOW, "You have " + unreadMessages + " unread message(s)!");
            } else {
                Log.println(Log.LIGHT_GREEN, "No new messages!");
            }

            Log.option(1, "Open next unread");
            Log.option(2, "Unread messages");
            Log.option(3, "All messages");
            Log.option(0, "Back");
            Log.println();

            Log.prompt("Enter your action: ");

            switch (Console.readChoice()) {
                case 1 -> nextUnread();
                case 2 -> messageSelectionMenu(true);
                case 3 -> messageSelectionMenu(false);
                case 0 -> { return; }
                default -> Log.error("Invalid choice");
            }
        }
    }


    private void nextUnread() {
        List<Message> messages = getUnreadMessages();
        if (messages.isEmpty()) {
            Log.println(Log.LIGHT_YELLOW, "No unread message!");
            return;
        }
        openMessage(messages.getLast());
    }

    private void messageSelectionMenu(boolean unreadOnly) {
        Log.heading(unreadOnly ? "Unread messages" : "All messages");
        List<Message> messages = unreadOnly ? getUnreadMessages() : getMessages();
        listMessages(messages, "No message yet.");
        if (messages.isEmpty())
            return;

        Log.println();
        Log.prompt("Choose a message (0 to go back): ");

        int choice = Console.readChoice();
        if (choice == 0) return;
        if (choice < 1 || choice > messages.size()) {
            Log.error("Invalid message number");
            return;
        }

        Message message = messages.get(messages.size() - choice);
        openMessage(message);
    }

    private void listMessages(List<Message> messages, String emptyMessage) {
        if (messages.isEmpty()) {
            Log.println(Log.LIGHT_YELLOW, emptyMessage);
            return;
        }

        int index = 1;
        for (int i = messages.size() - 1; i >= 0; i--) {
            Message message = messages.get(i);
            Log.option(index, "%s | %s | Day %d".formatted(message.getType(), message.getTitle(), message.getDay()));
            index++;
        }
    }

    private void openMessage(Message message) {
        message.print();
        message.setIsRead(true);
        Console.pass();
    }
}
