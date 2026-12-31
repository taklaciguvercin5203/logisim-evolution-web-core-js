package java.awt.event;
public class ActionEvent {
    private final String command;
    public ActionEvent(Object source, int id, String command) { this.command = command; }
    public String getActionCommand() { return command; }
}
