package java.awt.font;
public abstract class LineMetrics {
    public abstract float getAscent();
    public abstract float getDescent();
    public abstract float getHeight();
    public float getLeading() { return 1; }
    public float getStrikethroughOffset() { return 0; }
    public float getStrikethroughThickness() { return 1; }
}
