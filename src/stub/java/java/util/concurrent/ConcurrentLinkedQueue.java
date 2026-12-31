package java.util.concurrent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
public class ConcurrentLinkedQueue<E> implements Iterable<E> {
    private final List<E> items = new ArrayList<E>();
    public boolean add(E e) { return items.add(e); }
    public boolean offer(E e) { return items.add(e); }
    public E poll() { return items.isEmpty() ? null : items.remove(0); }
    public E peek() { return items.isEmpty() ? null : items.get(0); }
    public int size() { return items.size(); }
    public boolean isEmpty() { return items.isEmpty(); }
    public void clear() { items.clear(); }
    public boolean contains(Object o) { return items.contains(o); }
    public boolean remove(Object o) { return items.remove(o); }
    public Iterator<E> iterator() { return items.iterator(); }
}
