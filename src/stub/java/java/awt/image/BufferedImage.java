package java.awt.image;
public class BufferedImage extends java.awt.Image implements ImageObserver {
    public static final int TYPE_INT_ARGB = 2;
    public static final int TYPE_INT_RGB = 1;
    private final int width;
    private final int height;
    private final int type;
    public BufferedImage(int width, int height, int type) { this.width = width; this.height = height; this.type = type; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public int getType() { return type; }
    public java.awt.Graphics getGraphics() { return null; }
    public java.awt.Graphics2D createGraphics() { return null; }
    public int getRGB(int x, int y) { return 0; }
    public void setRGB(int x, int y, int rgb) {}
    public int getWidth(java.awt.image.ImageObserver observer) { return width; }
    public int getHeight(java.awt.image.ImageObserver observer) { return height; }
    public boolean imageUpdate(java.awt.Image img, int infoflags, int x, int y, int width, int height) { return true; }
}
