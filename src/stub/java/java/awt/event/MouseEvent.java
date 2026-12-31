package java.awt.event;
public class MouseEvent {
    private final int x;
    private final int y;
    private final int button;
    public MouseEvent(java.awt.Component source, int id, long when, int modifiers, int x, int y, int clickCount, boolean popupTrigger) { this.x = x; this.y = y; button = -1; }
    public MouseEvent(java.awt.Component source, int id, long when, int modifiers, int x, int y, int clickCount, boolean popupTrigger, int button) { this.x = x; this.y = y; this.button = button; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getButton() { return button; }
    public java.awt.Point getPoint() { return new java.awt.Point(x, y); }
}
