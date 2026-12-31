package javax.swing;
public class UIManager {
    public static String getString(Object key) { return getString(key, null); }
    public static String getString(Object key, java.util.Locale l) { Object v = get(key); return v == null ? null : String.valueOf(v); }
    public static Object get(Object key) { return null; }
    public static Object get(Object key, java.util.Locale l) { return null; }
    public static Object put(Object key, Object value) { return null; }
    public static Object getDefaults() { return null; }
}
