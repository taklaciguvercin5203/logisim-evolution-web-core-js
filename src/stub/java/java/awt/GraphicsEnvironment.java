package java.awt;
public class GraphicsEnvironment {
    public static GraphicsEnvironment getLocalGraphicsEnvironment() { return new GraphicsEnvironment(); }
    public boolean isHeadless() { return true; }
    public boolean isHeadlessInstance() { return true; }
    public String[] getAvailableFontFamilyNames() { return new String[0]; }
    public String[] getAvailableFontFamilyNames(java.util.Locale l) { return new String[0]; }
}
