package javax.swing;
public interface Scrollable {
    java.awt.Dimension getPreferredScrollableViewportSize();
    int getScrollableUnitIncrement(java.awt.Rectangle visibleRect, int orientation, int direction);
    int getScrollableBlockIncrement(java.awt.Rectangle visibleRect, int orientation, int direction);
    boolean getScrollableTracksViewportWidth();
    boolean getScrollableTracksViewportHeight();
}
