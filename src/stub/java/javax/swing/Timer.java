package javax.swing;
public class Timer {
    public static final int RESTART = 3;
    private int delay;
    private final java.awt.event.ActionListener listener;
    private boolean running;
    public Timer(int delay, java.awt.event.ActionListener listener) { this.delay = delay; this.listener = listener; }
    public void setDelay(int delay) { this.delay = delay; }
    public int getDelay() { return delay; }
    public void setInitialDelay(int d) {}
    public void setRepeats(boolean r) {}
    public void start() { running = true; }
    public void stop() { running = false; }
    public boolean isRunning() { return running; }
    public void restart() { running = true; }
    public void setActionCommand(String command) {}
}
