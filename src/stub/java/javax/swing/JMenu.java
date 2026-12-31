package javax.swing;
public class JMenu {
    private String text;
    private boolean enabled = true;
    private final java.util.List<Object> children = new java.util.ArrayList<Object>();
    public JMenu() {}
    public JMenu(String text) { this.text = text; }
    public JMenu(String text, boolean tearOff) { this.text = text; }
    public void setText(String t) { text = t; }
    public String getText() { return text; }
    public JMenuItem add(JMenuItem item) { children.add(item); return item; }
    public java.awt.Component add(java.awt.Component c) { children.add(c); return c; }
    public void addSeparator() {}
    public void setMnemonic(int m) {}
    public void setIcon(Icon icon) {}
    public void setEnabled(boolean b) { enabled = b; }
    public java.awt.Toolkit getToolkit() { return null; }
}
