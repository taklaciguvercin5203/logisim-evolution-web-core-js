package java.awt.event;
public class KeyEvent {
    public static final int VK_ESCAPE = 27;
    public static final int VK_ENTER = 10;
    public static final int VK_SHIFT = 16;
    public static final int VK_ALT = 18;
    public static final int VK_BACK_SPACE = 8;
    public static final int VK_DELETE = 127;
    public static final int VK_UP = 38;
    public static final int VK_DOWN = 40;
    public static final int VK_LEFT = 37;
    public static final int VK_RIGHT = 39;
    public static final int VK_TAB = 9;
    private final int keyCode;
    private final int modifiers;
    private final char keyChar;
    public KeyEvent(java.awt.Component source, int id, long when, int modifiers, int keyCode, char keyChar, int keyLocation) { this.keyCode = keyCode; this.modifiers = modifiers; this.keyChar = keyChar; }
    public int getKeyCode() { return keyCode; }
    public int getModifiersEx() { return modifiers; }
    public char getKeyChar() { return keyChar; }
    public boolean isAltDown() { return (modifiers & 8) != 0; }
    public boolean isControlDown() { return (modifiers & 2) != 0; }
    public boolean isShiftDown() { return (modifiers & 1) != 0; }
}
