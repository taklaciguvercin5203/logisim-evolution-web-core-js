package java.util.concurrent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
public class LinkedBlockingQueue<E> implements BlockingQueue<E> {
    private final List<E> items = new ArrayList<E>();
    public LinkedBlockingQueue() {}
    public LinkedBlockingQueue(int capacity) {}
    public LinkedBlockingQueue(java.util.Collection<? extends E> c) { if (c != null) items.addAll(c); }
    public boolean offer(E e) { return items.add(e); }
    public void put(E e) { items.add(e); }
    public E poll() { return items.isEmpty() ? null : items.remove(0); }
    public E take() {
        while (items.isEmpty()) {
            try { Thread.sleep(5); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); return null; }
        }
        return items.remove(0);
    }
    public E peek() { return items.isEmpty() ? null : items.get(0); }
    public int size() { return items.size(); }
    public boolean isEmpty() { return items.isEmpty(); }
    public boolean add(E e) { return items.add(e); }
    public void clear() { items.clear(); }
    public Iterator<E> iterator() { return items.iterator(); }
}
