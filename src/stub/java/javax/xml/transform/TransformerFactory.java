package javax.xml.transform;
public class TransformerFactory {
    protected TransformerFactory() {}
    public static TransformerFactory newInstance() { return new TransformerFactory(); }
    public Transformer newTransformer() throws TransformerException { return null; }
    public void setAttribute(String name, Object value) {}
}
