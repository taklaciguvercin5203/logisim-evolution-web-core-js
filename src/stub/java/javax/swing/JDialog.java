package javax.swing;
public class JDialog {
    private String title;
    private boolean modal;
    public JDialog() {}
    public JDialog(java.awt.Dialog owner) {}
    public JDialog(java.awt.Dialog owner, String title) { this.title = title; }
    public JDialog(java.awt.Dialog owner, String title, boolean modal) { this.title = title; this.modal = modal; }
    public JDialog(java.awt.Frame owner) {}
    public JDialog(java.awt.Frame owner, String title) { this.title = title; }
    public void setTitle(String t) { title = t; }
    public String getTitle() { return title; }
    public void setModal(boolean m) { modal = m; }
    public boolean isModal() { return modal; }
    public void dispose() {}
    public void setVisible(boolean v) {}
    public java.awt.Container getContentPane() { return null; }
    public void setUndecorated(boolean b) {}
}
