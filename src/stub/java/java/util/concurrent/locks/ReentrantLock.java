package java.util.concurrent.locks;
public class ReentrantLock implements Lock {
    public ReentrantLock() {}
    public ReentrantLock(boolean fair) {}
    public void lock() {}
    public void lockInterruptibly() throws InterruptedException {}
    public boolean tryLock() { return true; }
    public boolean tryLock(long time, java.util.concurrent.TimeUnit unit) throws InterruptedException { return true; }
    public void unlock() {}
    public Condition newCondition() { return new NoOpCondition(); }
    public boolean isLocked() { return false; }
    public boolean isHeldByCurrentThread() { return true; }
    public int getQueueLength() { return 0; }
    public boolean isFair() { return false; }
    private static class NoOpCondition implements Condition {
        public void await() throws InterruptedException {}
        public void awaitUninterruptibly() {}
        public long awaitNanos(long nanosTimeout) throws InterruptedException { return nanosTimeout; }
        public void signal() {}
        public void signalAll() {}
    }
}
