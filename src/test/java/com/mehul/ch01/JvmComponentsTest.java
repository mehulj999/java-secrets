package com.mehul.ch01;

import org.junit.jupiter.api.*;
import java.lang.management.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("1.2 JVM Components & Lifecycle")
class JvmComponentsTest {

    @Test
    @DisplayName("Heap committed memory must be >= heap used memory")
    void heapCommittedAlwaysGteUsed() {
        MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        assertTrue(heap.getCommitted() >= heap.getUsed(),
            "committed must always be >= used — JVM spec violation if false");
    }

    @Test
    @DisplayName("Heap used memory must be positive")
    void heapUsedIsPositive() {
        MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        assertTrue(heap.getUsed() > 0, "Heap used should be > 0 — JVM itself allocates objects");
    }

    @Test
    @DisplayName("At least one garbage collector must be active")
    void atLeastOneGarbageCollectorExists() {
        List<GarbageCollectorMXBean> gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        assertFalse(gcBeans.isEmpty(), "Every JVM must have at least one GC algorithm active");
    }

    @Test
    @DisplayName("GC collection counts must be non-negative")
    void gcCollectionCountsNonNegative() {
        ManagementFactory.getGarbageCollectorMXBeans().forEach(gc ->
            assertTrue(gc.getCollectionCount() >= 0,
                gc.getName() + " reported negative collection count")
        );
    }

    @Test
    @DisplayName("Available processors must be at least 1")
    void availableProcessorsAtLeastOne() {
        int cpus = ManagementFactory.getOperatingSystemMXBean().getAvailableProcessors();
        assertTrue(cpus >= 1, "Cannot run a JVM on zero processors");
    }

    @Test
    @DisplayName("JVM spec version must be parseable as a number")
    void jvmSpecVersionIsParseable() {
        String specVersion = ManagementFactory.getRuntimeMXBean().getSpecVersion();
        assertNotNull(specVersion);
        assertFalse(specVersion.isBlank());
        assertDoesNotThrow(() -> Double.parseDouble(specVersion),
            "Spec version '" + specVersion + "' should be numeric");
    }

    @Test
    @DisplayName("JVM uptime increases over time")
    void jvmUptimeIncreases() throws InterruptedException {
        RuntimeMXBean runtime = ManagementFactory.getRuntimeMXBean();
        long t1 = runtime.getUptime();
        Thread.sleep(10);
        long t2 = runtime.getUptime();
        assertTrue(t2 > t1, "JVM uptime should increase — t1=" + t1 + " t2=" + t2);
    }

    @Test
    @DisplayName("Thread count must be at least 1")
    void threadCountAtLeastOne() {
        assertTrue(ManagementFactory.getThreadMXBean().getThreadCount() >= 1,
            "At least the current test thread must be alive");
    }

    @Test
    @DisplayName("Total classes loaded must be >= currently loaded classes")
    void totalLoadedGteCurrentlyLoaded() {
        ClassLoadingMXBean cl = ManagementFactory.getClassLoadingMXBean();
        assertTrue(cl.getTotalLoadedClassCount() >= cl.getLoadedClassCount(),
            "Total loaded can never be less than currently loaded");
    }

    @Test
    @DisplayName("Shutdown hook can be registered and removed successfully")
    void shutdownHookCanBeRegisteredAndRemoved() {
        Thread hook = new Thread(() -> {}, "test-hook");
        Runtime runtime = Runtime.getRuntime();
        assertDoesNotThrow(() -> runtime.addShutdownHook(hook));
        assertTrue(runtime.removeShutdownHook(hook), "Hook should be removable after registration");
    }

    @Test
    @DisplayName("Removing an unregistered hook returns false")
    void removingUnregisteredHookReturnsFalse() {
        assertFalse(Runtime.getRuntime().removeShutdownHook(new Thread(() -> {}, "never-added")),
            "Removing an unregistered hook should return false");
    }

    @Test
    @DisplayName("Registering the same hook twice throws IllegalArgumentException")
    void registeredHookTwiceThrows() {
        Thread hook = new Thread(() -> {}, "duplicate-hook");
        Runtime runtime = Runtime.getRuntime();
        runtime.addShutdownHook(hook);
        assertThrows(IllegalArgumentException.class,
            () -> runtime.addShutdownHook(hook),
            "Registering the same hook twice should throw IllegalArgumentException");
        runtime.removeShutdownHook(hook);
    }
}
