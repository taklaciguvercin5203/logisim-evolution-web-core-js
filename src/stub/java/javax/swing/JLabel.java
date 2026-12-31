package javax.swing;
public class JLabel {
    private String text;
    public JLabel() {}
    public JLabel(String text) { this.text = text; }
    public void setText(String t) { text = t; }
    public String getText() { return text; }
    public void setHorizontalAlignment(int a) {}
    public void setVerticalAlignment(int a) {}
    public void setIcon(Icon icon) {}
}
