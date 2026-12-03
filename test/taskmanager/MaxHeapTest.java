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

        test("boş heap: peek ve extractMax istisna fırlatır", () -> {
            MaxHeap<Integer> h = new MaxHeap<>(NATURAL);
            assertTrue(h.isEmpty(), "boş olmalı");
            assertThrows(NoSuchElementException.class, h::peek);
            assertThrows(NoSuchElementException.class, h::extractMax);
        });

        test("insert sonrası peek en büyüğü verir", () -> {
            MaxHeap<Integer> h = new MaxHeap<>(NATURAL);
            for (int x : new int[]{5, 3, 17, 10, 84, 19, 6, 22, 9}) {
                h.insert(x);
                assertTrue(h.isValidHeap(), "her insert sonrası heap özelliği korunmalı");
            }
            assertEquals(84, h.peek());
            assertEquals(9, h.size());
        });

        test("extractMax azalan sırada döner", () -> {
            MaxHeap<Integer> h = new MaxHeap<>(NATURAL);
            for (int x : new int[]{4, 1, 7, 3, 8, 5, 7}) {
                h.insert(x);
            }
            int[] expected = {8, 7, 7, 5, 4, 3, 1};
            for (int e : expected) {
                assertEquals(e, h.extractMax());
                assertTrue(h.isValidHeap(), "extract sonrası heap özelliği korunmalı");
            }
            assertTrue(h.isEmpty(), "sonunda boş olmalı");
        });

        test("insert null reddedilir", () ->
                assertThrows(IllegalArgumentException.class, () -> new MaxHeap<>(NATURAL).insert(null)));

        test("kapasite dolunca büyür (1000 eleman)", () -> {
            MaxHeap<Integer> h = new MaxHeap<>(NATURAL, 2);
            for (int i = 0; i < 1000; i++) {
                h.insert(i);
            }
            assertEquals(1000, h.size());
            assertTrue(h.capacity() >= 1000, "kapasite büyümeli");
            assertEquals(999, h.peek());
            assertTrue(h.isValidHeap(), "heap geçerli olmalı");
        });

        test("heapify geçerli heap kurar ve orijinal diziyi bozmaz", () -> {
            Integer[] arr = {3, 9, 2, 1, 4, 5, 8, 7, 6};
            MaxHeap<Integer> h = MaxHeap.heapify(arr, NATURAL);
            assertTrue(h.isValidHeap(), "heapify sonrası heap özelliği sağlanmalı");
            assertEquals(9, h.peek());
            assertEquals(9, h.size());
            assertEquals(3, arr[0]);
        });

        test("heapify: boş ve tek elemanlı dizi", () -> {
            assertTrue(MaxHeap.heapify(new Integer[0], NATURAL).isEmpty(), "boş olmalı");
            assertEquals(42, MaxHeap.heapify(new Integer[]{42}, NATURAL).peek());
        });

        test("removeAt: kök, orta ve son eleman", () -> {
            MaxHeap<Integer> h = MaxHeap.heapify(new Integer[]{10, 20, 30, 40, 50, 60, 70}, NATURAL);
            assertEquals(70, h.removeAt(0));
            assertTrue(h.isValidHeap(), "kök silme sonrası geçerli");
            int idx40 = h.indexOf(x -> x == 40);
            assertEquals(40, h.removeAt(idx40));
            assertTrue(h.isValidHeap(), "orta silme sonrası geçerli");
            h.removeAt(h.size() - 1);
            assertTrue(h.isValidHeap(), "son silme sonrası geçerli");
            assertEquals(-1, h.indexOf(x -> x == 40));
            assertThrows(IndexOutOfBoundsException.class, () -> h.removeAt(99));
        });

        test("removeAt: yerine gelen eleman yukarı kaydırılmalı (sift-up durumu)", () -> {
            // Dizi: [100, 50, 90, 10, 20, 80, 85] geçerli bir heap.
            // index 4 (20) silinince yerine 85 gelir; ebeveyni 50'den büyük -> yukarı çıkmalı.
            MaxHeap<Integer> h = MaxHeap.heapify(new Integer[]{100, 50, 90, 10, 20, 80, 85}, NATURAL);
            int idx = h.indexOf(x -> x == 20);
            h.removeAt(idx);
            assertTrue(h.isValidHeap(), "heap özelliği korunmalı");
        });

        test("rastgele 500 işlem: heap her zaman geçerli", () -> {
            Random rnd = new Random(42);
            MaxHeap<Integer> h = new MaxHeap<>(NATURAL);
            for (int i = 0; i < 500; i++) {
                int op = rnd.nextInt(3);
                if (op < 2 || h.isEmpty()) {
                    h.insert(rnd.nextInt(1000));
                } else {
                    h.removeAt(rnd.nextInt(h.size()));
                }
                assertTrue(h.isValidHeap(), "işlem " + i + " sonrası heap bozuldu");
            }
        });

        test("heapSort büyükten küçüğe sıralar", () -> {
            Integer[] arr = {5, -2, 9, 0, 9, 3, 1};
            MaxHeap.heapSort(arr, NATURAL);
            Integer[] expected = {9, 9, 5, 3, 1, 0, -2};
            for (int i = 0; i < arr.length; i++) {
                assertEquals(expected[i], arr[i]);
            }
        });
    }
}
