package javax.swing;
public class JTextArea {
    private String text = "";
    private boolean editable = true;
    public JTextArea() {}
    public JTextArea(String text) { this.text = text == null ? "" : text; }
    public JTextArea(int rows, int cols) {}
    public void setText(String t) { text = t == null ? "" : t; }
    public String getText() { return text; }
    public void append(String s) { if (s != null) text += s; }
    public void setEditable(boolean b) { editable = b; }
    public void setLineWrap(boolean b) {}
    public void setWrapStyleWord(boolean b) {}
    public int getLineCount() { return text.isEmpty() ? 1 : text.split("\n", -1).length; }
    public void setCaretPosition(int p) {}
    public void setColumns(int c) {}
    public void setMargin(java.awt.Insets m) {}
}
