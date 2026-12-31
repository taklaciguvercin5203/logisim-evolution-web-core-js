package java.awt;
public class Dialog extends Window {
    private boolean modal;
    public void setModal(boolean m) { modal = m; }
    public boolean isModal() { return modal; }
    public void setTitle(String t) { super.setTitle(t); }
}
