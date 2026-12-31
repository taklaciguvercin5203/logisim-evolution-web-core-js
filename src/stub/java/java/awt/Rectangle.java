package java.awt;
import java.io.Serializable;
public class Rectangle implements Shape, Serializable {
    public int x;
    public int y;
    public int width;
    public int height;
    public Rectangle() {}
    public Rectangle(int x, int y, int w, int h) { this.x = x; this.y = y; width = w; height = h; }
    public Rectangle(int w, int h) { width = w; height = h; }
    public Rectangle(Point p, Dimension d) { x = p.x; y = p.y; width = d.width; height = d.height; }
    public Rectangle(Rectangle r) { x = r.x; y = r.y; width = r.width; height = r.height; }
    public void setBounds(int x, int y, int w, int h) { this.x = x; this.y = y; width = w; height = h; }
    public void setBounds(Rectangle r) { setBounds(r.x, r.y, r.width, r.height); }
    public void setLocation(int x, int y) { this.x = x; this.y = y; }
    public void setSize(int w, int h) { width = w; height = h; }
    public Rectangle getBounds() { return new Rectangle(x, y, width, height); }
    public void grow(int h, int v) { x -= h; y -= v; width += 2 * h; height += 2 * v; }
    public void translate(int dx, int dy) { x += dx; y += dy; }
    public boolean contains(int px, int py) { return px >= x && py >= y && px < x + width && py < y + height; }
    public boolean contains(Point p) { return contains(p.x, p.y); }
    public boolean isEmpty() { return width <= 0 || height <= 0; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void add(int nx, int ny) {
        if (width <= 0 || height <= 0) { x = nx; y = ny; width = 1; height = 1; return; }
        int x2 = Math.max(x + width, nx + 1);
        int y2 = Math.max(y + height, ny + 1);
        x = Math.min(x, nx); y = Math.min(y, ny);
        width = x2 - x; height = y2 - y;
    }
    public String toString() { return "java.awt.Rectangle[x=" + x + ",y=" + y + ",width=" + width + ",height=" + height + "]"; }
}
