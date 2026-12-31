package java.awt;
public class FontMetrics {
    private final Font font;
    public FontMetrics(Font font) { this.font = font; }
    public Font getFont() { return font; }
    public int stringWidth(String s) { return s == null ? 0 : s.length() * (font != null ? Math.max(1, font.getSize() / 2) : 6); }
    public int charsWidth(char[] data, int off, int len) { return len * (font != null ? Math.max(1, font.getSize() / 2) : 6); }
    public int getHeight() { return font != null ? font.getSize() + 4 : 14; }
    public int getAscent() { return font != null ? font.getSize() : 10; }
    public int getMaxAscent() { return getAscent(); }
    public int getDescent() { return 2; }
    public int getMaxDescent() { return 2; }
    public int getLeading() { return 1; }
}
