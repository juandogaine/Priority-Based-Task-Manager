package taskmanager;

import static taskmanager.TestRunner.*;

import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Random;

import taskmanager.ds.MaxHeap;

final class MaxHeapTest {
    private static final Comparator<Integer> NATURAL = Integer::compare;

    static void run() {
        suite("MaxHeap");

        test("empty heap: peek and extractMax throw", () -> {
            MaxHeap<Integer> h = new MaxHeap<>(NATURAL);
            assertTrue(h.isEmpty(), "should be empty");
            assertThrows(NoSuchElementException.class, h::peek);
            assertThrows(NoSuchElementException.class, h::extractMax);
        });

        test("peek returns the maximum after inserts", () -> {
            MaxHeap<Integer> h = new MaxHeap<>(NATURAL);
            for (int x : new int[]{5, 3, 17, 10, 84, 19, 6, 22, 9}) {
                h.insert(x);
                assertTrue(h.isValidHeap(), "heap property must hold after every insert");
            }
            assertEquals(84, h.peek());
            assertEquals(9, h.size());
        });

        test("extractMax returns elements in descending order", () -> {
            MaxHeap<Integer> h = new MaxHeap<>(NATURAL);
            for (int x : new int[]{4, 1, 7, 3, 8, 5, 7}) {
                h.insert(x);
            }
            int[] expected = {8, 7, 7, 5, 4, 3, 1};
            for (int e : expected) {
                assertEquals(e, h.extractMax());
                assertTrue(h.isValidHeap(), "heap property must hold after extract");
            }
            assertTrue(h.isEmpty(), "should be empty at the end");
        });

        test("inserting null is rejected", () ->
                assertThrows(IllegalArgumentException.class, () -> new MaxHeap<>(NATURAL).insert(null)));

        test("grows when capacity is full (1000 elements)", () -> {
            MaxHeap<Integer> h = new MaxHeap<>(NATURAL, 2);
            for (int i = 0; i < 1000; i++) {
                h.insert(i);
            }
            assertEquals(1000, h.size());
            assertTrue(h.capacity() >= 1000, "capacity should grow");
            assertEquals(999, h.peek());
            assertTrue(h.isValidHeap(), "heap should be valid");
        });

        test("heapify builds a valid heap and does not modify the original array", () -> {
            Integer[] arr = {3, 9, 2, 1, 4, 5, 8, 7, 6};
            MaxHeap<Integer> h = MaxHeap.heapify(arr, NATURAL);
            assertTrue(h.isValidHeap(), "heap property must hold after heapify");
            assertEquals(9, h.peek());
            assertEquals(9, h.size());
            assertEquals(3, arr[0]);
        });

        test("heapify: empty and single-element arrays", () -> {
            assertTrue(MaxHeap.heapify(new Integer[0], NATURAL).isEmpty(), "should be empty");
            assertEquals(42, MaxHeap.heapify(new Integer[]{42}, NATURAL).peek());
        });

        test("removeAt: root, middle and last element", () -> {
            MaxHeap<Integer> h = MaxHeap.heapify(new Integer[]{10, 20, 30, 40, 50, 60, 70}, NATURAL);
            assertEquals(70, h.removeAt(0));
            assertTrue(h.isValidHeap(), "valid after removing the root");
            int idx40 = h.indexOf(x -> x == 40);
            assertEquals(40, h.removeAt(idx40));
            assertTrue(h.isValidHeap(), "valid after removing from the middle");
            h.removeAt(h.size() - 1);
            assertTrue(h.isValidHeap(), "valid after removing the last element");
            assertEquals(-1, h.indexOf(x -> x == 40));
            assertThrows(IndexOutOfBoundsException.class, () -> h.removeAt(99));
        });

        test("removeAt: replacement element must be sifted up", () -> {
            // [100, 50, 90, 10, 20, 80, 85] is a valid heap.
            // Removing index 4 (20) moves 85 there; it is greater than its parent 50 -> must move up.
            MaxHeap<Integer> h = MaxHeap.heapify(new Integer[]{100, 50, 90, 10, 20, 80, 85}, NATURAL);
            int idx = h.indexOf(x -> x == 20);
            h.removeAt(idx);
            assertTrue(h.isValidHeap(), "heap property must be preserved");
        });

        test("500 random operations: heap is always valid", () -> {
            Random rnd = new Random(42);
            MaxHeap<Integer> h = new MaxHeap<>(NATURAL);
            for (int i = 0; i < 500; i++) {
                int op = rnd.nextInt(3);
                if (op < 2 || h.isEmpty()) {
                    h.insert(rnd.nextInt(1000));
                } else {
                    h.removeAt(rnd.nextInt(h.size()));
                }
                assertTrue(h.isValidHeap(), "heap broken after operation " + i);
            }
        });

        test("heapSort sorts from greatest to smallest", () -> {
            Integer[] arr = {5, -2, 9, 0, 9, 3, 1};
            MaxHeap.heapSort(arr, NATURAL);
            Integer[] expected = {9, 9, 5, 3, 1, 0, -2};
            for (int i = 0; i < arr.length; i++) {
                assertEquals(expected[i], arr[i]);
            }
        });
    }
}
