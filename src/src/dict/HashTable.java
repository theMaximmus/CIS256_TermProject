package dict;

/**
 * A simple hash table with chaining.
 * Resizes to keep load factor roughly constant.
 */
public class HashTable {

    private Entry[] buckets;
    private int size;
    private int capacity;
    private static final double MAX_LOAD_FACTOR = 0.75;
    private static final double MIN_LOAD_FACTOR = 0.25;

    public HashTable() {
        this(11); // Initial capacity
    }

    public HashTable(int initCapacity) {
        this.capacity = initCapacity;
        this.buckets = new Entry[capacity];
        this.size = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private int compFunction(int code) {
        return Math.abs(code) % capacity;
    }

    public Object find(Object key) {
        if (key == null) return null;
        int bucket = compFunction(key.hashCode());
        Entry curr = buckets[bucket];
        while (curr != null) {
            if (key.equals(curr.key)) {
                return curr.value;
            }
            curr = curr.next;
        }
        return null;
    }

    public void insert(Object key, Object value) {
        if (key == null) return;
        int bucket = compFunction(key.hashCode());
        Entry curr = buckets[bucket];
        while (curr != null) {
            if (key.equals(curr.key)) {
                curr.value = value; // Update existing
                return;
            }
            curr = curr.next;
        }
        // Add new entry
        buckets[bucket] = new Entry(key, value, buckets[bucket]);
        size++;

        if ((double) size / capacity > MAX_LOAD_FACTOR) {
            resize(capacity * 2 + 1);
        }
    }

    public Object remove(Object key) {
        if (key == null) return null;
        int bucket = compFunction(key.hashCode());
        Entry curr = buckets[bucket];
        Entry prev = null;

        while (curr != null) {
            if (key.equals(curr.key)) {
                if (prev == null) {
                    buckets[bucket] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                size--;

                // Shrink if necessary
                // if ((double) size / capacity < MIN_LOAD_FACTOR && capacity > 11) {
                //   resize(capacity / 2);
                // }

                return curr.value;
            }
            prev = curr;
            curr = curr.next;
        }
        return null;
    }

    private void resize(int newCapacity) {
        Entry[] oldBuckets = buckets;
        buckets = new Entry[newCapacity];
        int oldCapacity = capacity;
        capacity = newCapacity;
        size = 0; // Reset size and re-insert

        for (int i = 0; i < oldCapacity; i++) {
            Entry curr = oldBuckets[i];
            while (curr != null) {
                insert(curr.key, curr.value);
                curr = curr.next;
            }
        }
    }
}