package java.util.concurrent.locks;
public class ReentrantReadWriteLock implements ReadWriteLock {
    private final Lock readLock = new NoOpLock();
    private final Lock writeLock = new NoOpLock();
    public ReentrantReadWriteLock() {}
    public ReentrantReadWriteLock(boolean fair) {}
    public Lock readLock() { return readLock; }
    public Lock writeLock() { return writeLock; }
    private static class NoOpLock implements Lock {
        public void lock() {}
        public void lockInterruptibly() throws InterruptedException {}
        public boolean tryLock() { return true; }
        public boolean tryLock(long time, java.util.concurrent.TimeUnit unit) throws InterruptedException { return true; }
        public void unlock() {}
        public Condition newCondition() { return null; }
    }
}
