package java.awt;
import java.io.Serializable;
public class Color implements Serializable {
    public static final Color WHITE = new Color(255,255,255);
    public static final Color LIGHT_GRAY = new Color(192,192,192);
    public static final Color GRAY = new Color(128,128,128);
    public static final Color DARK_GRAY = new Color(64,64,64);
    public static final Color BLACK = new Color(0,0,0);
    public static final Color RED = new Color(255,0,0);
    public static final Color PINK = new Color(255,175,175);
    public static final Color ORANGE = new Color(255,200,0);
    public static final Color YELLOW = new Color(255,255,0);
    public static final Color GREEN = new Color(0,255,0);
    public static final Color MAGENTA = new Color(255,0,255);
    public static final Color CYAN = new Color(0,255,255);
    public static final Color BLUE = new Color(0,0,255);
    private final int rgb;
    private final int alpha;
    public Color(int r, int g, int b) { this(r, g, b, 255); }
    public Color(int r, int g, int b, int a) { rgb = ((r & 0xff) << 16) | ((g & 0xff) << 8) | (b & 0xff); alpha = a; }
    public Color(int rgb) { this.rgb = rgb; this.alpha = 255; }
    public int getRed() { return (rgb >> 16) & 0xff; }
    public int getGreen() { return (rgb >> 8) & 0xff; }
    public int getBlue() { return rgb & 0xff; }
    public int getAlpha() { return alpha; }
    public int getRGB() { return rgb; }
    public Color brighter() { return this; }
    public Color darker() { return this; }
    public boolean equals(Object o) { return o instanceof Color && ((Color) o).rgb == rgb; }
    public int hashCode() { return rgb; }
    public String toString() { return "java.awt.Color[r=" + getRed() + ",g=" + getGreen() + ",b=" + getBlue() + "]"; }
}
