package javax.swing;
public class KeyStroke {
    private final int keyCode;
    private final int modifiers;
    private KeyStroke(int keyCode, int modifiers) { this.keyCode = keyCode; this.modifiers = modifiers; }
    public static KeyStroke getKeyStroke(int keyCode, int modifiers) { return new KeyStroke(keyCode, modifiers); }
    public static KeyStroke getKeyStroke(int keyCode, int modifiers, boolean onKeyRelease) { return new KeyStroke(keyCode, modifiers); }
    public static KeyStroke getKeyStroke(char keyChar) { return new KeyStroke(keyChar, 0); }
    public static KeyStroke getKeyStroke(String s) { return s == null ? null : new KeyStroke(s.hashCode(), 0); }
    public int getKeyCode() { return keyCode; }
    public int getModifiers() { return modifiers; }
    public String toString() { return "KeyStroke[keyCode=" + keyCode + ",modifiers=" + modifiers + "]"; }
}
