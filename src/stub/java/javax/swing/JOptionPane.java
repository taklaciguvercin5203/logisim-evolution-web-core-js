package javax.swing;
public class JOptionPane {
    public static final int ERROR_MESSAGE = 0;
    public static final int INFORMATION_MESSAGE = 1;
    public static final int WARNING_MESSAGE = 2;
    public static final int QUESTION_MESSAGE = 3;
    public static final int PLAIN_MESSAGE = -1;
    public static final int YES_OPTION = 0;
    public static final int NO_OPTION = 1;
    public static final int CANCEL_OPTION = 2;
    public static final int OK_OPTION = 0;
    public static final int CLOSED_OPTION = -1;
    public static final int DEFAULT_OPTION = -1;
    public static void showMessageDialog(java.awt.Component parent, Object message) {}
    public static void showMessageDialog(java.awt.Component parent, Object message, String title, int messageType) {}
    public static void showMessageDialog(java.awt.Component parent, Object message, String title, int messageType, Icon icon) {}
    public static int showConfirmDialog(java.awt.Component parent, Object message) { return NO_OPTION; }
    public static int showConfirmDialog(java.awt.Component parent, Object message, String title, int optionType) { return NO_OPTION; }
    public static int showConfirmDialog(java.awt.Component parent, Object message, String title, int optionType, int messageType) { return NO_OPTION; }
    public static String showInputDialog(java.awt.Component parent, Object message) { return null; }
    public static String showInputDialog(java.awt.Component parent, Object message, Object initialValue) { return null; }
    public static Object showInputDialog(java.awt.Component parent, Object message, String title, int messageType) { return null; }
    public static int showOptionDialog(java.awt.Component parent, Object message, String title, int optionType, int messageType, Icon icon, Object[] options, Object initialValue) { return 1; }
}
