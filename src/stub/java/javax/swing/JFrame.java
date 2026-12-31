package javax.swing;
public class JFrame extends java.awt.Frame {
    public JFrame() {}
    public JFrame(String title) { setTitle(title); }
    public java.awt.Container getContentPane() { return this; }
    public void setDefaultCloseOperation(int op) {}
    public void setJMenuBar(JMenuBar menuBar) {}
}
