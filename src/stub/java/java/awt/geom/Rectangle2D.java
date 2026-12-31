package java.awt.geom;
public class Rectangle2D implements java.awt.Shape {
    private final double x;
    private final double y;
    private final double w;
    private final double h;
    public Rectangle2D(double x, double y, double w, double h) { this.x = x; this.y = y; this.w = w; this.h = h; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return w; }
    public double getHeight() { return h; }
    public java.awt.Rectangle getBounds() { return new java.awt.Rectangle((int) x, (int) y, (int) w, (int) h); }
    public boolean contains(int px, int py) { return px >= x && py >= y && px < x + w && py < y + h; }
}
