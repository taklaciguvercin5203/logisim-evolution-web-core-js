package java.awt;
public class Window extends Container {
    private String title;
    public void setTitle(String t) { title = t; }
    public String getTitle() { return title; }
    public void dispose() {}
    public void pack() {}
    public void toFront() {}
    public void setLocationRelativeTo(Component c) {}
    public void setAlwaysOnTop(boolean b) {}
    public void setResizable(boolean b) {}
}
