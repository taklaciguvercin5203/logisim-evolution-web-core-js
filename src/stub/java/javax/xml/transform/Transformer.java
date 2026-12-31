package javax.xml.transform;
public class Transformer {
    protected Transformer() {}
    public void setOutputProperty(String name, String value) {}
    public void transform(Source xmlSource, Result outputTarget) throws TransformerException {}
    public void setOutputProperties(Object props) {}
}
