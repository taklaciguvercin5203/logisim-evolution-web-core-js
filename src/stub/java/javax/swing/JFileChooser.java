package javax.swing;
public class JFileChooser {
    public static final int APPROVE_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    public static final int ERROR_OPTION = -1;
    public static final int OPEN_DIALOG = 0;
    public static final int SAVE_DIALOG = 1;
    public JFileChooser() {}
    public JFileChooser(String currentDirectoryPath) {}
    public JFileChooser(java.io.File currentDirectory) {}
    public int showOpenDialog(java.awt.Component parent) { return CANCEL_OPTION; }
    public int showSaveDialog(java.awt.Component parent) { return CANCEL_OPTION; }
    public java.io.File getSelectedFile() { return null; }
    public void setSelectedFile(java.io.File file) {}
    public void addChoosableFileFilter(javax.swing.filechooser.FileFilter filter) {}
    public void setFileFilter(javax.swing.filechooser.FileFilter filter) {}
    public void setDialogTitle(String dialogTitle) {}
    public void setFileSelectionMode(int mode) {}
    public void setMultiSelectionEnabled(boolean b) {}
}
