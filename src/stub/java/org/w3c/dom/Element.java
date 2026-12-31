package org.w3c.dom;
public interface Element extends Node {
    String getAttribute(String name);
    void setAttribute(String name, String value);
    void removeAttribute(String name);
    boolean hasAttribute(String name);
    String getTagName();
    NodeList getElementsByTagName(String name);
}
