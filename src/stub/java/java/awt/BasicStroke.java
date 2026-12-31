package java.awt;
public class BasicStroke {
    public static final int CAP_BUTT = 0;
    public static final int CAP_ROUND = 1;
    public static final int CAP_SQUARE = 2;
    public static final int JOIN_MITER = 0;
    public static final int JOIN_ROUND = 1;
    public static final int JOIN_BEVEL = 2;
    private final float width;
    public BasicStroke(float width) { this.width = width; }
    public BasicStroke(float width, int cap, int join) { this.width = width; }
    public BasicStroke(float width, int cap, int join, float miterlimit) { this.width = width; }
    public BasicStroke(float width, int cap, int join, float miterlimit, float[] dash, float dashPhase) { this.width = width; }
    public float getLineWidth() { return width; }
}
