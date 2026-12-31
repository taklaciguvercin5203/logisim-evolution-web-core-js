package java.awt.datatransfer;
public class DataFlavor {
    public static final String javaJVMLocalObjectMimeType = "application/x-java-jvm-local-objectref";
    public static final String javaSerializedObjectMimeType = "application/x-java-serialized-object";
    public static final String stringFlavorEncoding = "unicode";
    public static final DataFlavor stringFlavor = new DataFlavor();
    private final String mimeType;
    public DataFlavor() { mimeType = javaJVMLocalObjectMimeType; }
    public DataFlavor(String mimeType) { this.mimeType = mimeType; }
    public DataFlavor(String mimeType, String humanPresentableName) { this.mimeType = mimeType; }
    public String getMimeType() { return mimeType; }
    public String getHumanPresentableName() { return "data"; }
    public boolean equals(Object o) { return o instanceof DataFlavor && ((DataFlavor) o).mimeType.equals(mimeType); }
    public int hashCode() { return mimeType.hashCode(); }
}
