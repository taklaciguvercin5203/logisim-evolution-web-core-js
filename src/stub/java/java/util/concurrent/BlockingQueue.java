package java.util.concurrent;
public interface BlockingQueue<E> extends Iterable<E> {
    boolean offer(E e);
    void put(E e);
    E poll();
    E take();
    E peek();
    int size();
}
