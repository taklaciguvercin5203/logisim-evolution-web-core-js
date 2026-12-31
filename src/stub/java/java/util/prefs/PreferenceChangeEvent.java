package java.util.prefs;
public class PreferenceChangeEvent extends java.util.EventObject {
    private final String key;
    private final String newValue;
    public PreferenceChangeEvent(Preferences node, String key, String newValue) {
        super(node);
        this.key = key;
        this.newValue = newValue;
    }
    public Preferences getNode() { return (Preferences) getSource(); }
    public String getKey() { return key; }
    public String getNewValue() { return newValue; }
}
