package javax.xml.transform.stream;
public class StreamResult {
    private Object stream;
    public StreamResult() {}
    public StreamResult(java.io.OutputStream outputStream) { stream = outputStream; }
    public StreamResult(java.io.Writer writer) { stream = writer; }
    public StreamResult(String systemId) { stream = systemId; }
    public void setOutputStream(java.io.OutputStream outputStream) { stream = outputStream; }
    public void setWriter(java.io.Writer writer) { stream = writer; }
    public Object getOutputStream() { return stream; }
}
