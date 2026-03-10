package com.mehul.ch01.memory;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 * Section 1.8 — Java Memory Model
 * ============================================================
 *
 *  ┌──────────────────────────────────────────────────────────┐
 *  │                    JVM Memory Layout                      │
 *  │                                                           │
 *  │  ┌─────────────────────────────┐  ← shared across threads│
 *  │  │           HEAP              │                          │
 *  │  │  ┌──────────┐ ┌──────────┐ │                          │
 *  │  │  │  Young   │ │  Old     │ │                          │
 *  │  │  │  Gen     │ │  Gen     │ │                          │
 *  │  └─────────────────────────────┘                          │
 *  │                                                           │
 *  │  ┌───────────┐  ← per-thread                             │
 *  │  │   STACK   │  (primitive locals, references, frames)   │
 *  │  └───────────┘                                            │
 *  │                                                           │
 *  │  ┌──────────────┐  ← shared (Java 8+, replaced PermGen)  │
 *  │  │  METASPACE   │  (class metadata, static data)         │
 *  │  └──────────────┘                                         │
 *  └──────────────────────────────────────────────────────────┘
 */
public class MemoryModelDemo {

    public static void run() {
        System.out.println("=== 1.8 Java Memory Model ===\n");

        demonstrateHeapGrowth();
        demonstrateStackBehaviour();
        demonstrateWeakReferenceGc();
        demonstrateMemoryPressure();
    }

    /**
     * Objects live on the heap regardless of where they are created.
     * Local variables hold REFERENCES (on the stack); objects are on the heap.
     *
     * EDGE CASE: committed > used is normal — the JVM reserves memory
     * from the OS in chunks larger than what's actively used.
     */
    private static void demonstrateHeapGrowth() {
        System.out.println("--- 1.8.1 Heap Memory Growth ---");
        MemoryMXBean memBean = ManagementFactory.getMemoryMXBean();

        long before = memBean.getHeapMemoryUsage().getUsed();
        System.out.printf("Heap used BEFORE allocation : %,d bytes%n", before);

        // Allocate ~10MB of byte arrays on the heap
        List<byte[]> chunks = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            chunks.add(new byte[1024 * 1024]); // 1MB each
        }

        long after = memBean.getHeapMemoryUsage().getUsed();
        System.out.printf("Heap used AFTER  10MB alloc : %,d bytes%n", after);
        System.out.printf("Increase                    : %,d bytes (~%d MB)%n",
                (after - before), (after - before) / (1024 * 1024));

        // Null the reference → chunks become GC-eligible
        chunks = null;
        System.gc();
        System.runFinalization();

        long afterGc = memBean.getHeapMemoryUsage().getUsed();
        System.out.printf("Heap used AFTER  GC hint    : %,d bytes%n", afterGc);
        System.out.println();
    }

    /**
     * Each method call pushes a STACK FRAME containing:
     * local variables, operand stack, and the return address.
     *
     * Primitive values (int, long, etc.) live ENTIRELY on the stack.
     * Object REFERENCES live on the stack; the object is on the heap.
     *
     * EDGE CASE: Stack overflow throws StackOverflowError (an Error,
     * not Exception) when recursion depth exhausts the thread stack
     * (default ~512KB–1MB, configurable with -Xss).
     */
    private static void demonstrateStackBehaviour() {
        System.out.println("--- 1.8.1 Stack Memory Behaviour ---");

        System.out.println("""
            Stack vs Heap:
            
              void myMethod() {
                int x = 42;          ← STACK: primitive lives here entirely
                String s = "hello";  ← STACK: reference lives here
                                        HEAP:  the String object lives here
              }
              When myMethod() returns, its frame is popped.
              The String object becomes eligible for GC.
            """);

        System.out.println("Demonstrating StackOverflowError (infinite recursion):");
        try {
            infiniteRecursion(0);
        } catch (StackOverflowError e) {
            System.out.println("  StackOverflowError caught!");
            System.out.println("  → Each recursive call pushed a new frame onto the stack.");
            System.out.println("  → Stack space exhausted → StackOverflowError thrown.");
            System.out.println("  → This is an Error, not an Exception — JVM resource exhaustion.\n");
        }
    }

    /** Recursively calls itself until the thread stack is exhausted */
    private static int infiniteRecursion(int depth) {
        return infiniteRecursion(depth + 1);
    }

    /**
     * WeakReference — the GC may collect the referent even when a
     * reference exists, if memory pressure demands it.
     *
     * EDGE CASE: weakRef.get() returns null after GC collection.
     * ALWAYS null-check before using.
     *
     * Use cases: caches, canonicalization maps, listener registries
     * (prevents memory leaks when listeners are never explicitly removed).
     */
    private static void demonstrateWeakReferenceGc() {
        System.out.println("--- Weak References & GC ---");

        // No strong reference → GC is free to collect this
        WeakReference<byte[]> weakRef =
                new WeakReference<>(new byte[1024 * 1024]);

        System.out.println("Before GC, weakRef.get() != null : " + (weakRef.get() != null));

        System.gc();
        System.runFinalization();

        byte[] retrieved = weakRef.get();
        System.out.println("After  GC, weakRef.get() != null : " + (retrieved != null));
        System.out.println("  → null = GC collected it (no strong reference existed)");
        System.out.println("  → non-null = GC hasn't run yet (timing-dependent)\n");
    }

    /**
     * Memory pressure monitoring — watching heap utilisation.
     * In production, this pattern is used to trigger backpressure
     * (slow down intake) before OOM occurs.
     */
    private static void demonstrateMemoryPressure() {
        System.out.println("--- Memory Pressure Monitoring ---");
        MemoryMXBean mem = ManagementFactory.getMemoryMXBean();
        long used = mem.getHeapMemoryUsage().getUsed();
        long max  = mem.getHeapMemoryUsage().getMax();

        if (max > 0) {
            double usagePct = (used * 100.0) / max;
            System.out.printf("Current heap utilisation : %.1f%% (%,d / %,d bytes)%n",
                    usagePct, used, max);
            System.out.println(usagePct > 80
                    ? "  ⚠ WARNING: Heap > 80% — consider triggering backpressure"
                    : "  ✓ Heap utilisation is healthy");
        } else {
            System.out.println("Max heap is unbounded (-Xmx not set)");
        }
        System.out.println();
    }
}