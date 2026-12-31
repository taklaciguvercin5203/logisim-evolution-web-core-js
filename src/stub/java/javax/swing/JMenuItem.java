package javax.swing;
public class JMenuItem {
    private String text;
    private boolean enabled = true;
    private java.awt.event.ActionListener actionListener;
    public JMenuItem() {}
    public JMenuItem(String text) { this.text = text; }
    public void setText(String t) { text = t; }
    public String getText() { return text; }
    public void addActionListener(java.awt.event.ActionListener l) { actionListener = l; }
    public void setAccelerator(KeyStroke k) {}
    public void setMnemonic(int m) {}
    public void setEnabled(boolean b) { enabled = b; }
    public void doClick() { if (actionListener != null) actionListener.actionPerformed(new java.awt.event.ActionEvent(this, 0, text)); }
}
