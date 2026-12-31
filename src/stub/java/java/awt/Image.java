package java.awt;
public abstract class Image {
    public static final int SCALE_DEFAULT = 1;
    public abstract int getWidth(java.awt.image.ImageObserver observer);
    public abstract int getHeight(java.awt.image.ImageObserver observer);
    public abstract Graphics getGraphics();
    public Image getScaledInstance(int w, int h, int hints) { return this; }
}
