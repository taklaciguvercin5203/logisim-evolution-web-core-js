package java.awt;
import java.io.Serializable;
public class Dimension implements Serializable {
    public int width;
    public int height;
    public Dimension() {}
    public Dimension(int width, int height) { this.width = width; this.height = height; }
    public Dimension(Dimension d) { width = d.width; height = d.height; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public Dimension getSize() { return new Dimension(width, height); }
    public void setSize(int w, int h) { width = w; height = h; }
    public void setSize(Dimension d) { width = d.width; height = d.height; }
    public boolean equals(Object o) { return o instanceof Dimension && ((Dimension) o).width == width && ((Dimension) o).height == height; }
    public int hashCode() { return width * 31 + height; }
    public String toString() { return "java.awt.Dimension[width=" + width + ",height=" + height + "]"; }
}
