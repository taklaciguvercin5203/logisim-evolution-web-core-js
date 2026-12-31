package javax.xml.parsers;
public class DocumentBuilderFactory {
    protected DocumentBuilderFactory() {}
    public static DocumentBuilderFactory newInstance() { return new DocumentBuilderFactory(); }
    public DocumentBuilder newDocumentBuilder() { return null; }
    public void setFeature(String name, boolean value) {}
    public void setXIncludeAware(boolean state) {}
    public void setNamespaceAware(boolean awareness) {}
    public void setExpandEntityReferences(boolean expandEntityRef) {}
}
