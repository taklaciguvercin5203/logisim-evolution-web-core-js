package java.awt;
public class Toolkit {
    private static final Toolkit INSTANCE = new Toolkit();
    public static Toolkit getDefaultToolkit() { return INSTANCE; }
    public Dimension getScreenSize() { return new Dimension(1280, 800); }
    public String getProperty(String key, String def) { return def; }
    public Object createImage(String filename) { return null; }
    public Object createImage(java.net.URL url) { return null; }
    public Object createImage(byte[] imagedata) { return null; }
    public void beep() {}
    public java.awt.datatransfer.Clipboard getSystemClipboard() { return new java.awt.datatransfer.Clipboard("system"); }
    public int getMenuShortcutKeyMaskEx() { return 2; }
}
