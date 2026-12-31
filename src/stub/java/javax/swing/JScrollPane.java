package javax.swing;
public class JScrollPane {
    private java.awt.Component view;
    public JScrollPane() {}
    public JScrollPane(java.awt.Component view) { setViewportView(view); }
    public void setViewportView(java.awt.Component view) { this.view = view; }
    public java.awt.Component getViewportView() { return view; }
}
