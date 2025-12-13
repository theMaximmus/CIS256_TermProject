package dict;

public class Entry {
    public Object key;
    public Object value;
    public Entry next; // For chaining

    public Entry(Object key, Object value, Entry next) {
        this.key = key;
        this.value = value;
        this.next = next;
    }
}