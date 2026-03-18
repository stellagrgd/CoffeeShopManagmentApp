package student.coffeeshopapp;

public class LogItem {

    private int log_id;
    private String action_time;
    private String username;
    private String action_type;
    private String description;

    public LogItem(int id, String time, String user, String type, String desc) {
        this.log_id = id;
        this.action_time = time;
        this.username = user;
        this.action_type = type;
        this.description = desc;
    }

    public int getLog_id() { return log_id; }
    public String getAction_time() { return action_time; }
    public String getUsername() { return username; }
    public String getAction_type() { return action_type; }
    public String getDescription() { return description; }
}