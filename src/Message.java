import tool.Log;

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

    public void print() {
        Log.heading(title);
        Log.println(Log.LIGHT_PURPLE, "Day " + day);
        Log.println(Log.CYAN, "From: " + from);
        Log.println(Log.CYAN, "Type: " + type);
        Log.println();

        Log.println(context);
        Log.println();

        Log.println("Thank you!");
        Log.println(from);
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
