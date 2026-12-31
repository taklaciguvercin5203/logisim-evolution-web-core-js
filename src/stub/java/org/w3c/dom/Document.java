package org.w3c.dom;
public interface Document extends Node {
    Element getDocumentElement();
    Element createElement(String tagName);
    Text createTextNode(String data);
    void normalize();
}
