package java.util.concurrent.locks;
public interface Condition {
    void await() throws InterruptedException;
    void awaitUninterruptibly();
    long awaitNanos(long nanosTimeout) throws InterruptedException;
    void signal();
    void signalAll();
}
