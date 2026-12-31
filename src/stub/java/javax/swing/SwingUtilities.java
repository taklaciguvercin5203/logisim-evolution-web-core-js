package javax.swing;
public class SwingUtilities {
    public static void invokeLater(Runnable doRun) { if (doRun != null) doRun.run(); }
    public static void invokeAndWait(Runnable doRun) { if (doRun != null) doRun.run(); }
    public static boolean isEventDispatchThread() { return true; }
    public static java.awt.Component getRootPane(java.awt.Component c) { return c == null ? null : c.getParent(); }
}
