package javax.swing.border;
public interface Border {
    void paintBorder(java.awt.Component c, java.awt.Graphics g, int x, int y, int width, int height);
    java.awt.Insets getBorderInsets(java.awt.Component c);
    boolean isBorderOpaque();
}
