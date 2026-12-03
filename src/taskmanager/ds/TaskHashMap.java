package taskmanager.ds;

import taskmanager.model.Task;

/**
 * Hash Map from ID (int) to Task that resolves collisions with
 * <b>separate chaining</b>.
 *
 * <pre>
 * buckets: [0] -> null
 *          [1] -> (17, T) -> (1, T) -> null     &lt;- collision chain
 *          [2] -> (2, T) -> null
 *          ...
 * </pre>
 *
 * When the load factor (size / capacity) exceeds {@value #LOAD_FACTOR},
 * the capacity is doubled and all entries are redistributed (rehash).
 *
 * <pre>
 *              Average    Worst case (all keys in the same bucket)
 * put          O(1)       O(n)
 * get          O(1)       O(n)
 * remove       O(1)       O(n)
 * rehash       O(n)       (rare; amortized O(1))
 * values       O(n + capacity)
 * </pre>
 */
public class TaskHashMap {
    private static final int DEFAULT_CAPACITY = 16;      // must be a power of two
    private static final double LOAD_FACTOR = 0.75;

    /** A single key-value node in a chain. */
    private static final class Node {
        final int key;
        Task value;
        Node next;

        Node(int key, Task value, Node next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Node[] buckets;
    private int size;

    public TaskHashMap() {
        this(DEFAULT_CAPACITY);
    }

    public TaskHashMap(int initialCapacity) {
        int cap = 1;
        while (cap < initialCapacity) {
            cap <<= 1;               // round up to the next power of two
        }
        buckets = new Node[cap];
    }

    /**
     * Hash function: mixes the bits with Fibonacci hashing so that sequential
     * IDs (1,2,3...) spread well, then masks by capacity.
     * Since the capacity is a power of two, {@code h & (cap - 1)} == {@code h mod cap}.
     */
    private static int indexFor(int key, int capacity) {
        int h = key * 0x9E3779B9;    // golden ratio constant
        h ^= (h >>> 16);
        return h & (capacity - 1);
    }

    /** Inserts or updates. Returns the old value if the key already existed, otherwise null. */
    public Task put(int key, Task value) {
        if (value == null) {
            throw new IllegalArgumentException("Cannot insert a null value");
        }
        int idx = indexFor(key, buckets.length);
        for (Node n = buckets[idx]; n != null; n = n.next) {
            if (n.key == key) {
                Task old = n.value;
                n.value = value;
                return old;
            }
        }
        buckets[idx] = new Node(key, value, buckets[idx]);   // insert at the head of the chain: O(1)
        size++;
        if (size > buckets.length * LOAD_FACTOR) {
            resize();
        }
        return null;
    }

    /** Returns the task for the key, or null. */
    public Task get(int key) {
        int idx = indexFor(key, buckets.length);
        for (Node n = buckets[idx]; n != null; n = n.next) {
            if (n.key == key) {
                return n.value;
            }
        }
        return null;
    }

    public boolean containsKey(int key) {
        return get(key) != null;
    }

    /** Removes the key and returns its value, or null if absent. */
    public Task remove(int key) {
        int idx = indexFor(key, buckets.length);
        Node prev = null;
        for (Node n = buckets[idx]; n != null; prev = n, n = n.next) {
            if (n.key == key) {
                if (prev == null) {
                    buckets[idx] = n.next;   // removing the head of the chain
                } else {
                    prev.next = n.next;      // skipping a middle/last node
                }
                size--;
                return n.value;
            }
        }
        return null;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int capacity() {
        return buckets.length;
    }

    /** Returns all values (unordered) as an array. */
    public Task[] values() {
        Task[] result = new Task[size];
        int i = 0;
        for (Node head : buckets) {
            for (Node n = head; n != null; n = n.next) {
                result[i++] = n.value;
            }
        }
        return result;
    }

    /** Length of the longest collision chain (shows distribution quality). */
    public int longestChain() {
        int max = 0;
        for (Node head : buckets) {
            int len = 0;
            for (Node n = head; n != null; n = n.next) {
                len++;
            }
            max = Math.max(max, len);
        }
        return max;
    }

    /** Doubles the capacity and moves every node to its new index. O(n) */
    private void resize() {
        Node[] old = buckets;
        buckets = new Node[old.length * 2];
        for (Node head : old) {
            Node n = head;
            while (n != null) {
                Node next = n.next;
                int idx = indexFor(n.key, buckets.length);
                n.next = buckets[idx];
                buckets[idx] = n;
                n = next;
            }
        }
    }
}
