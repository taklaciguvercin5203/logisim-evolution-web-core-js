package java.awt;
public class Frame extends Window {
    public static final int NORMAL = 0;
    public static final int MAXIMIZED_BOTH = 6;
    public Frame() {}
    public Frame(String title) { setTitle(title); }
    public void setExtendedState(int state) {}
    public void setIconImage(Image image) {}
    public void setDefaultCloseOperation(int op) {}
}
