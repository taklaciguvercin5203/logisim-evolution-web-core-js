package javax.swing;
public class JMenuBar {
    private final java.util.List<JMenu> menus = new java.util.ArrayList<JMenu>();
    public JMenu add(JMenu menu) { menus.add(menu); return menu; }
}
