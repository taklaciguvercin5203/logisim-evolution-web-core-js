package javax.swing;
/** Tip referansi icin yalnizca minimal JComponent. */
public class JComponent {
    protected String toolTipText;
    public void setToolTipText(String text) { toolTipText = text; }
    public String getToolTipText() { return toolTipText; }
    public void setBorder(javax.swing.border.Border border) {}
    public void setFont(java.awt.Font font) {}
}
