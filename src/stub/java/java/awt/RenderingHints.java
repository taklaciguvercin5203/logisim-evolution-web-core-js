package java.awt;
import java.util.HashMap;
import java.util.Map;
public class RenderingHints {
    public static class Key {
        private final String id;
        Key(String id) { this.id = id; }
        public String toString() { return id; }
    }
    public static final Key KEY_ANTIALIASING = new Key("KEY_ANTIALIASING");
    public static final Key KEY_TEXT_ANTIALIASING = new Key("KEY_TEXT_ANTIALIASING");
    public static final Key KEY_INTERPOLATION = new Key("KEY_INTERPOLATION");
    public static final Key KEY_RENDERING = new Key("KEY_RENDERING");
    public static final Object VALUE_ANTIALIAS_ON = new Object();
    public static final Object VALUE_ANTIALIAS_OFF = new Object();
    public static final Object VALUE_TEXT_ANTIALIAS_ON = new Object();
    public static final Object VALUE_INTERPOLATION_BILINEAR = new Object();
    public static final Object VALUE_RENDER_QUALITY = new Object();
    private final Map<Object, Object> map = new HashMap<Object, Object>();
    public RenderingHints() {}
    public Object put(Object key, Object value) { return map.put(key, value); }
    public Object get(Object key) { return map.get(key); }
}
