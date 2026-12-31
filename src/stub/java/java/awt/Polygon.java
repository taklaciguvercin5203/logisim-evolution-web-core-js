package java.awt;
/** JDK-uyumlu minimal Polygon (Shape arayuzu bilincli olarak uygulanmaz). */
public class Polygon {
    public int npoints;
    public int[] xpoints;
    public int[] ypoints;
    public Polygon() {}
    public Polygon(int[] xpoints, int[] ypoints, int npoints) { this.xpoints = xpoints; this.ypoints = ypoints; this.npoints = npoints; }
    public int[] getXpoints() { return xpoints; }
    public int[] getYpoints() { return ypoints; }
    public Rectangle getBounds() { return new Rectangle(); }
    public boolean contains(int x, int y) { return false; }
}
