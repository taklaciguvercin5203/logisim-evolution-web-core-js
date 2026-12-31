package java.awt.datatransfer;
public class Clipboard {
    private Transferable content;
    public Clipboard(String name) {}
    public void setContents(Transferable contents, ClipboardOwner owner) { content = contents; }
    public Transferable getContents(Object requestor) { return content; }
    public Transferable getData() { return content; }
}
