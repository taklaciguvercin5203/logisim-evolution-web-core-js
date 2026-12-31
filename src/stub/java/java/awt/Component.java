package java.awt;
public class Component {
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    protected boolean visible = true;
    protected boolean enabled = true;
    protected Font font;
    protected Color foreground;
    protected Color background;
    protected Cursor cursor;
    protected java.awt.Container parent;
    protected java.util.ArrayList<java.awt.event.MouseListener> mouseListeners;
    protected java.util.ArrayList<java.awt.event.KeyListener> keyListeners;
    protected java.util.ArrayList<java.awt.event.ComponentListener> componentListeners;
    protected java.awt.Dimension preferredDimension;
    public Component() {}
    public void setVisible(boolean v) { visible = v; }
    public boolean isVisible() { return visible; }
    public void setEnabled(boolean e) { enabled = e; }
    public boolean isEnabled() { return enabled; }
    public void setLocation(int nx, int ny) { x = nx; y = ny; }
    public void setLocation(Point p) { x = p.x; y = p.y; }
    public Point getLocation() { return new Point(x, y); }
    public void setSize(int w, int h) { width = w; height = h; }
    public void setSize(Dimension d) { width = d.width; height = d.height; }
    public Dimension getSize() { return new Dimension(width, height); }
    public void setBounds(int bx, int by, int w, int h) { x = bx; y = by; width = w; height = h; }
    public void setBounds(Rectangle r) { setBounds(r.x, r.y, r.width, r.height); }
    public Rectangle getBounds() { return new Rectangle(x, y, width, height); }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setPreferredSize(Dimension d) { preferredDimension = d; }
    public Dimension getPreferredSize() { return preferredDimension != null ? preferredDimension : getSize(); }
    public void setFont(Font f) { font = f; }
    public Font getFont() { return font; }
    public void setForeground(Color c) { foreground = c; }
    public Color getForeground() { return foreground; }
    public void setBackground(Color c) { background = c; }
    public Color getBackground() { return background; }
    public void setCursor(Cursor c) { cursor = c; }
    public Cursor getCursor() { return cursor != null ? cursor : Cursor.getDefaultCursor(); }
    public java.awt.Container getParent() { return parent; }
    public void repaint() {}
    public void repaint(long tm, int x, int y, int w, int h) {}
    public void repaint(int x, int y, int w, int h) {}
    public void addMouseListener(java.awt.event.MouseListener l) { if (mouseListeners == null) mouseListeners = new java.util.ArrayList<java.awt.event.MouseListener>(); mouseListeners.add(l); }
    public void removeMouseListener(java.awt.event.MouseListener l) { if (mouseListeners != null) mouseListeners.remove(l); }
    public void addKeyListener(java.awt.event.KeyListener l) { if (keyListeners == null) keyListeners = new java.util.ArrayList<java.awt.event.KeyListener>(); keyListeners.add(l); }
    public void removeKeyListener(java.awt.event.KeyListener l) { if (keyListeners != null) keyListeners.remove(l); }
    public void addComponentListener(java.awt.event.ComponentListener l) { if (componentListeners == null) componentListeners = new java.util.ArrayList<java.awt.event.ComponentListener>(); componentListeners.add(l); }
    public void removeComponentListener(java.awt.event.ComponentListener l) { if (componentListeners != null) componentListeners.remove(l); }
    public java.awt.im.InputMethodRequests getInputMethodRequests() { return null; }
    public Graphics getGraphics() { return null; }
    public boolean isShowing() { return visible; }
    public void invalidate() {}
    public void validate() {}
    public Component getComponentAt(int px, int py) { return this; }
    public boolean hasFocus() { return false; }
    public void requestFocus() {}
    public void requestFocusInWindow() {}
    public void setFocusable(boolean b) {}
    public void setToolTipText(String s) {}
    public void setOpaque(boolean b) {}
    public void setFocusTraversalKeysEnabled(boolean b) {}
    public java.awt.Toolkit getToolkit() { return null; }
}
