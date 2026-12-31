package java.awt;
public class Container extends Component {
    protected final java.util.List<Component> children = new java.util.ArrayList<Component>();
    public Component add(Component comp) { children.add(comp); return comp; }
    public Component add(Component comp, int index) { children.add(index, comp); return comp; }
    public void add(String name, Component comp) { children.add(comp); }
    public void remove(Component comp) { children.remove(comp); }
    public void remove(int index) { if (index >= 0 && index < children.size()) children.remove(index); }
    public void removeAll() { children.clear(); }
    public Component[] getComponents() { return children.toArray(new Component[children.size()]); }
    public int getComponentCount() { return children.size(); }
    public void setLayout(Object mgr) {}
    public void doLayout() {}
    public java.awt.Container getParent() { return parent; }
    public Graphics getGraphics() { return null; }
}
