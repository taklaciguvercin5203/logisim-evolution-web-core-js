package java.util.prefs;
import java.util.HashMap;
import java.util.Map;
public abstract class Preferences {
    private static final Preferences USER_ROOT = new MemoryPrefs(null, "");
    public static final int MAX_KEY_LENGTH = 80;
    public static final int MAX_VALUE_LENGTH = 8192;
    public static final int MAX_NAME_LENGTH = 40;
    public static Preferences userRoot() { return USER_ROOT; }
    public static Preferences systemRoot() { return USER_ROOT; }
    public abstract String get(String key, String def);
    public abstract void put(String key, String value);
    public abstract Preferences node(String pathName);
    public abstract String[] keys() throws BackingStoreException;
    public abstract String[] childrenNames() throws BackingStoreException;
    public abstract void remove(String key);
    public abstract void flush() throws BackingStoreException;
    public abstract void sync() throws BackingStoreException;
    public static Preferences userNodeForPackage(Class<?> c) { return USER_ROOT; }
    public boolean getBoolean(String key, boolean def) { String v = get(key, null); return v == null ? def : Boolean.parseBoolean(v); }
    public void putBoolean(String key, boolean value) { put(key, String.valueOf(value)); }
    public int getInt(String key, int def) { String v = get(key, null); try { return v == null ? def : Integer.parseInt(v); } catch (NumberFormatException e) { return def; } }
    public void putInt(String key, int value) { put(key, String.valueOf(value)); }
    public long getLong(String key, long def) { String v = get(key, null); try { return v == null ? def : Long.parseLong(v); } catch (NumberFormatException e) { return def; } }
    public void putLong(String key, long value) { put(key, String.valueOf(value)); }
    public float getFloat(String key, float def) { String v = get(key, null); try { return v == null ? def : Float.parseFloat(v); } catch (NumberFormatException e) { return def; } }
    public void putFloat(String key, float value) { put(key, String.valueOf(value)); }
    public double getDouble(String key, double def) { String v = get(key, null); try { return v == null ? def : Double.parseDouble(v); } catch (NumberFormatException e) { return def; } }
    public void putDouble(String key, double value) { put(key, String.valueOf(value)); }
    public void addPreferenceChangeListener(PreferenceChangeListener pcl) {}
    public void removePreferenceChangeListener(PreferenceChangeListener pcl) {}
    public void removeNode() throws BackingStoreException {}
    public void clear() throws BackingStoreException {}
    public byte[] getByteArray(String key, byte[] def) { return def; }
    public void putByteArray(String key, byte[] value) {}
    public static class MemoryPrefs extends Preferences {
        private final Map<String, String> map = new HashMap<String, String>();
        private final String path;
        MemoryPrefs(MemoryPrefs parent, String path) { this.path = path; }
        public String get(String key, String def) { String v = map.get(key); return v == null ? def : v; }
        public void put(String key, String value) { map.put(key, value); }
        public Preferences node(String pathName) { return this; }
        public String[] keys() { return map.keySet().toArray(new String[map.size()]); }
        public String[] childrenNames() { return new String[0]; }
        public void remove(String key) { map.remove(key); }
        public void flush() {}
        public void sync() {}
    }
}
