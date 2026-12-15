public class Message {
    private int day;
    private String from;
    private String title;
    private String type;  // comment, employee, ...
    private String context;
    private boolean isRead;

    public Message(int day, String from, String type, String title, String context) {
        this.day = day;
        this.from = from;
        this.type = type;
        this.title = title;
        this.context = context;
        this.isRead = false;
    }

    public boolean isUnread() {
        return !isRead;
    }

    public void setIsRead(boolean isRead) {
        this.isRead = isRead;
    }

    public int getDay() {
        return day;
    }

    public String getFrom() {
        return from;
    }

    public String getTitle() {
        return title;
    }

    public String getType() {
        return type;
    }

    public String getContext() {
        return context;
    }
}
