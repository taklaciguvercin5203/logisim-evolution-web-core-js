package java.awt;
public class Graphics2D extends Graphics {
    private BasicStroke stroke;
    private final java.util.Map<Object, Object> hints = new java.util.HashMap<Object, Object>();
    public void setStroke(BasicStroke s) { stroke = s; }
    public BasicStroke getStroke() { return stroke; }
    public void draw(Shape s) {}
    public void fill(Shape s) {}
    public void rotate(double theta) {}
    public void rotate(double theta, double x, double y) {}
    public void scale(double sx, double sy) {}
    public void setRenderingHint(Object key, Object value) { if (key != null) hints.put(key, value); }
    public void setRenderingHint(java.awt.RenderingHints.Key key, Object value) { if (key != null) hints.put(key, value); }
    public Object getRenderingHint(Object key) { return hints.get(key); }
    public void drawRenderedImage(java.awt.image.BufferedImage img, Object xform) {}
    public void drawImage(Image img, Object xform, Object obs) {}
    public boolean drawImage(Image img, int dx1, int dy1, int dx2, int dy2, int sx1, int sy1, int sx2, int sy2,
            Color bgcolor, java.awt.image.ImageObserver observer) { return true; }
    public java.awt.font.FontRenderContext getFontRenderContext() { return null; }
    public void setTransform(Object xform) {}
    public void setComposite(Object c) {}
    public void dispose() {}
}
