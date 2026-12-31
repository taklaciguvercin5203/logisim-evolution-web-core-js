package java.awt;
import java.io.Serializable;
public class Font implements Serializable {
    public static final int PLAIN = 0;
    public static final int BOLD = 1;
    public static final int ITALIC = 2;
    public static final String MONOSPACED = "Monospaced";
    public static final String SANS_SERIF = "SansSerif";
    private final String name;
    private final int style;
    private final float size;
    public Font(String name, int style, float size) { this.name = name == null ? "Default" : name; this.style = style; this.size = size; }
    public Font(String name, int style, int size) { this(name, style, (float) size); }
    public String getName() { return name; }
    public String getFontName() { return name; }
    public String getFamily() { return name; }
    public int getStyle() { return style; }
    public int getSize() { return Math.round(size); }
    public float getSize2D() { return size; }
    public boolean isBold() { return (style & BOLD) != 0; }
    public boolean isItalic() { return (style & ITALIC) != 0; }
    public boolean isPlain() { return style == PLAIN; }
    public Font deriveFont(int newStyle) { return new Font(name, newStyle, size); }
    public static Font decode(String str) { return new Font("Default", PLAIN, 12); }
    public Font deriveFont(float newSize) { return new Font(name, style, newSize); }
    public java.awt.font.LineMetrics getLineMetrics(String str, java.awt.font.FontRenderContext frc) {
        return null;
    }
    public java.awt.geom.Rectangle2D getStringBounds(String str, java.awt.font.FontRenderContext frc) {
        return null;
    }
    public String toString() { return "java.awt.Font[family=" + name + ",style=" + style + ",size=" + size + "]"; }
}
