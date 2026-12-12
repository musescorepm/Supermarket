import tool.Log;

public class Message {
    private int day;
    private String from;
    private String title;
    private String type;  // comment, employee, ...
    private String context;
    private boolean isRead;

    Message(int day, String from, String type, String title, String context) {
        this.day = day;
        this.from = from;
        this.type = type;
        this.title = title;
        this.context = context;
        this.isRead = false;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setIsRead(boolean isRead) {
        this.isRead = isRead;
    }

    public void print() {
        Log.green("---------- " + title + " ----------");
        Log.blue("Day " + day);
        Log.yellow("From: " + from);
        Log.yellow("Type: " + type);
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
