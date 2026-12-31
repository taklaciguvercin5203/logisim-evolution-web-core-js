package javax.swing;
public class JButton {
    private String text;
    private boolean enabled = true;
    private java.awt.event.ActionListener actionListener;
    public JButton() {}
    public JButton(String text) { this.text = text; }
    public void setText(String t) { text = t; }
    public String getText() { return text; }
    public void addActionListener(java.awt.event.ActionListener l) { actionListener = l; }
    public void removeActionListener(java.awt.event.ActionListener l) { actionListener = null; }
    public void setMnemonic(int m) {}
    public void setEnabled(boolean b) { enabled = b; }
    public void setToolTipText(String t) {}
    public void doClick() { if (actionListener != null) actionListener.actionPerformed(new java.awt.event.ActionEvent(this, 0, text)); }
}
