package taskmanager.ds;

import taskmanager.model.Task;

/**
 * <b>Singly linked list</b> holding the history of completed tasks.
 * <p>
 * A newly completed task is added to the front of the list, so the history
 * is kept in "newest to oldest" order and insertion is O(1).
 * Thanks to the {@code tail} reference, appending to the end is also O(1).
 *
 * <pre>
 * head -> [#7] -> [#3] -> [#5] -> null
 *                          ^ tail
 *
 * addFirst / addLast   O(1)
 * getFirst / getLast   O(1)
 * findById             O(n)
 * removeById           O(n)
 * toArray              O(n)
 * </pre>
 */
public class CompletedTaskList {

    private static final class Node {
        final Task task;
        Node next;

        Node(Task task, Node next) {
            this.task = task;
            this.next = next;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    /** Adds to the front (the most recently completed task). O(1) */
    public void addFirst(Task task) {
        requireNonNull(task);
        head = new Node(task, head);
        if (tail == null) {
            tail = head;
        }
        size++;
    }

    /** Adds to the end. O(1) */
    public void addLast(Task task) {
        requireNonNull(task);
        Node node = new Node(task, null);
        if (tail == null) {
            head = tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    /** The most recently added (first) task, or null if the list is empty. */
    public Task getFirst() {
        return head == null ? null : head.task;
    }

    public Task getLast() {
        return tail == null ? null : tail.task;
    }

    /** Linear search. O(n) */
    public Task findById(int id) {
        for (Node n = head; n != null; n = n.next) {
            if (n.task.getId() == id) {
                return n.task;
            }
        }
        return null;
    }

    /** Removes by ID and returns the removed task, or null if absent. O(n) */
    public Task removeById(int id) {
        Node prev = null;
        for (Node n = head; n != null; prev = n, n = n.next) {
            if (n.task.getId() == id) {
                if (prev == null) {
                    head = n.next;           // removing from the front
                } else {
                    prev.next = n.next;      // removing from the middle/end
                }
                if (n == tail) {
                    tail = prev;             // if the last node was removed, move tail back
                }
                size--;
                return n.task;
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

    /** Array from front to back (newest to oldest). O(n) */
    public Task[] toArray() {
        Task[] result = new Task[size];
        int i = 0;
        for (Node n = head; n != null; n = n.next) {
            result[i++] = n.task;
        }
        return result;
    }

    private static void requireNonNull(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Cannot add a null task");
        }
    }
}
