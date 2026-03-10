package com.mehul.ch01;

import org.junit.jupiter.api.*;
import java.lang.management.ManagementFactory;
import java.lang.ref.WeakReference;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("1.8 Java Memory Model")
class MemoryModelDemoTest {

    @Test
    @DisplayName("Heap used increases after large allocation")
    void heapUsedIncreasesAfterAllocation() {
        long before = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();

        byte[][] blocks = new byte[5][];
        for (int i = 0; i < 5; i++) {
            blocks[i] = new byte[1024 * 1024]; // 1MB each
        }

        long after = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
        assertTrue(after > before + (4 * 1024 * 1024),
            "Heap used should grow by at least 4MB. Before=" + before + " After=" + after);

        assertNotNull(blocks[0]); // keep reference alive
    }

    @Test
    @DisplayName("StackOverflowError is thrown on infinite recursion")
    void stackOverflowOnInfiniteRecursion() {
        assertThrows(StackOverflowError.class, MemoryModelDemoTest::recurse);
    }

    private static void recurse() { recurse(); }

    @Test
    @DisplayName("WeakReference returns non-null while a strong reference exists")
    void weakReferenceNonNullWithStrongRef() {
        byte[] strongRef = new byte[1024];
        WeakReference<byte[]> weak = new WeakReference<>(strongRef);
        assertNotNull(weak.get(), "WeakReference.get() must not be null while strong ref exists");
        assertNotNull(strongRef);
    }

    @Test
    @DisplayName("Integer MAX_VALUE + 1 wraps to MIN_VALUE")
    void integerOverflowBehaviour() {
        Integer boxed = Integer.MAX_VALUE;
        int primitive = boxed + 1;
        assertEquals(Integer.MIN_VALUE, primitive, "Integer overflow should wrap modularly");
    }

    @Test
    @DisplayName("Heap max is either positive or -1 (unlimited)")
    void heapMaxIsPositiveOrUnlimited() {
        long max = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getMax();
        assertTrue(max > 0 || max == -1L, "Heap max should be positive or -1, got: " + max);
    }

    @Test
    @DisplayName("System.gc() hint does not throw")
    void systemGcDoesNotThrow() {
        assertDoesNotThrow(() -> { System.gc(); System.runFinalization(); });
    }
}
