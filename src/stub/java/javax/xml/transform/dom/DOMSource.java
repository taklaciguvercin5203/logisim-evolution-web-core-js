package javax.xml.transform.dom;
public class DOMSource {
    private org.w3c.dom.Node node;
    public DOMSource() {}
    public DOMSource(org.w3c.dom.Node node) { this.node = node; }
    public void setNode(org.w3c.dom.Node node) { this.node = node; }
    public org.w3c.dom.Node getNode() { return node; }
}
