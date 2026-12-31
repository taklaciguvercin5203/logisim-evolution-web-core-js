package java.awt;
public class Graphics {
    protected Color color;
    protected Font font;
    protected Shape clip;
    public Graphics() {}
    public void setColor(Color c) { color = c; }
    public Color getColor() { return color; }
    public void setPaintMode() {}
    public void setXORMode(Color c1) {}
    public void setFont(Font f) { font = f; }
    public Font getFont() { return font; }
    public FontMetrics getFontMetrics() { return getFontMetrics(font); }
    public FontMetrics getFontMetrics(Font f) { return null; }
    public Rectangle getClipBounds() { return new Rectangle(); }
    public Shape getClip() { return clip; }
    public void clipRect(int x, int y, int w, int h) {}
    public void setClip(int x, int y, int w, int h) {}
    public void setClip(Shape c) { clip = c; }
    public void copyArea(int x, int y, int w, int h, int dx, int dy) {}
    public void drawLine(int x1, int y1, int x2, int y2) {}
    public void drawRect(int x, int y, int w, int h) {}
    public void fillRect(int x, int y, int w, int h) {}
    public void drawRoundRect(int x, int y, int w, int h, int aw, int ah) {}
    public void fillRoundRect(int x, int y, int w, int h, int aw, int ah) {}
    public void drawOval(int x, int y, int w, int h) {}
    public void fillOval(int x, int y, int w, int h) {}
    public void drawArc(int x, int y, int w, int h, int sa, int aa) {}
    public void fillArc(int x, int y, int w, int h, int sa, int aa) {}
    public void drawPolyline(int[] xs, int[] ys, int n) {}
    public void drawPolygon(int[] xs, int[] ys, int n) {}
    public void drawPolygon(Polygon p) {}
    public void fillPolygon(int[] xs, int[] ys, int n) {}
    public void fillPolygon(Polygon p) {}
    public void drawString(String str, int x, int y) {}
    public void drawString(String str, float x, float y) {}
    public void drawString(java.text.AttributedCharacterIterator iterator, int x, int y) {}
    public void drawChars(char[] data, int off, int len, int x, int y) {}
    public void drawBytes(byte[] data, int off, int len, int x, int y) {}
    public boolean drawImage(Image img, int x, int y, java.awt.image.ImageObserver obs) { return true; }
    public boolean drawImage(Image img, int x, int y, int w, int h, java.awt.image.ImageObserver obs) { return true; }
    public boolean drawImage(Image img, int x, int y, Color bgcolor, java.awt.image.ImageObserver obs) { return true; }
    public boolean drawImage(Image img, int x, int y, int w, int h, Color bgcolor, java.awt.image.ImageObserver obs) { return true; }
    public boolean drawImage(Image img, int dx1, int dy1, int dx2, int dy2, int sx1, int sy1, int sx2, int sy2, java.awt.image.ImageObserver obs) { return true; }
    public boolean drawImage(Image img, int dx1, int dy1, int dx2, int dy2, int sx1, int sy1, int sx2, int sy2, Color bgcolor, java.awt.image.ImageObserver obs) { return true; }
    public Graphics create() { return this; }
    public Graphics create(int x, int y, int w, int h) { return this; }
    public void dispose() {}
    public void translate(int x, int y) {}
}
