package java.awt;
import java.io.Serializable;
public class Point implements Serializable {
    public int x;
    public int y;
    public Point() {}
    public Point(int x, int y) { this.x = x; this.y = y; }
    public void setLocation(int x, int y) { this.x = x; this.y = y; }
    public void translate(int dx, int dy) { x += dx; y += dy; }
    public boolean equals(Object o) { return o instanceof Point && ((Point) o).x == x && ((Point) o).y == y; }
    public int hashCode() { return x * 31 + y; }
    public String toString() { return "java.awt.Point[x=" + x + ",y=" + y + "]"; }
}
