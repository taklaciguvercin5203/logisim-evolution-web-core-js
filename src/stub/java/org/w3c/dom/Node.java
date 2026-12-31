package org.w3c.dom;
public interface Node {
    String getNodeName();
    String getNodeValue();
    short getNodeType();
    Object getFirstChild();
    Object getDocumentElement();
    void normalize();
    Node appendChild(Node newChild);
    Node insertBefore(Node newChild, Node refChild);
    Node removeChild(Node oldChild);
    NodeList getChildNodes();
    NamedNodeMap getAttributes();
    Node getParentNode();
    Node getNextSibling();
    Node getPreviousSibling();
    boolean hasChildNodes();
    void setTextContent(String text);
    String getTextContent();
}
