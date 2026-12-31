package javax.swing;
public class ImageIcon implements Icon {
    private java.awt.Image image;
    public ImageIcon() {}
    public ImageIcon(java.awt.Image image) { this.image = image; }
    public ImageIcon(java.net.URL location) {}
    public ImageIcon(String filename) {}
    public ImageIcon(byte[] imageData) {}
    public ImageIcon(byte[] imageData, String description) {}
    public void setImage(java.awt.Image image) { this.image = image; }
    public java.awt.Image getImage() { return image; }
    public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {}
    public int getIconWidth() { return image != null ? Math.max(1, image.getWidth(null)) : 0; }
    public int getIconHeight() { return image != null ? Math.max(1, image.getHeight(null)) : 0; }
    public String getDescription() { return null; }
}
