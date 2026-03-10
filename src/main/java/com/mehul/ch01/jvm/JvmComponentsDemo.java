package com.mehul.ch01.jvm;

import java.lang.management.*;
import java.util.List;

/**
 * ============================================================
 * Section 1.2.1 — JVM Components
 * ============================================================
 *
 * The JVM is not a single monolithic engine. It is composed of
 * distinct subsystems that work together at runtime:
 *
 *  ┌─────────────────────────────────────────────┐
 *  │                   JVM                        │
 *  │  ┌──────────┐  ┌──────────┐  ┌───────────┐ │
 *  │  │  Class   │  │Execution │  │  Memory   │ │
 *  │  │  Loader  │  │  Engine  │  │  Manager  │ │
 *  │  └──────────┘  └──────────┘  └───────────┘ │
 *  │  ┌──────────────────────────────────────┐   │
 *  │  │        Runtime Data Areas             │   │
 *  │  │  Heap | Stack | Method Area | PC Reg │   │
 *  │  └──────────────────────────────────────┘   │
 *  └─────────────────────────────────────────────┘
 *
 * Java's java.lang.management package exposes these components
 * as MXBean interfaces — a live window into the running JVM.
 */
public class JvmComponentsDemo {

    public static void run() {
        System.out.println("=== 1.2.1 JVM Components ===\n");

        inspectRuntimeComponent();
        inspectMemoryComponent();
        inspectGarbageCollectors();
        inspectThreadComponent();
        inspectClassLoadingComponent();
        inspectOperatingSystemComponent();
        inspectCompilationComponent();
    }

    /**
     * RuntimeMXBean: exposes JVM identity and startup information.
     * Useful for logging the environment your app is running in.
     */
    private static void inspectRuntimeComponent() {
        RuntimeMXBean runtime = ManagementFactory.getRuntimeMXBean();

        System.out.println("--- Runtime Component ---");
        // The VM name tells you which JVM implementation is running
        // e.g. "Java HotSpot(TM) 64-Bit Server VM" or "OpenJDK 64-Bit Server VM"
        System.out.println("JVM Name        : " + runtime.getVmName());
        System.out.println("JVM Vendor      : " + runtime.getVmVendor());
        System.out.println("JVM Version     : " + runtime.getVmVersion());
        System.out.println("Spec Name       : " + runtime.getSpecName());
        System.out.println("Spec Version    : " + runtime.getSpecVersion());
        System.out.println("Uptime (ms)     : " + runtime.getUptime());

        // Input arguments passed to the JVM (not the main() args)
        // This is where you'd see -Xmx, -XX flags, etc.
        List<String> jvmArgs = runtime.getInputArguments();
        System.out.println("JVM Args        : " + (jvmArgs.isEmpty() ? "(none)" : jvmArgs));
        System.out.println();
    }

    /**
     * MemoryMXBean: reports on heap and non-heap memory usage.
     *
     * HEAP memory     = where Java objects live (GC manages this)
     * NON-HEAP memory = Metaspace, code cache, JVM internals
     *
     * EDGE CASE: committed > used is normal — the JVM reserves
     * memory from the OS in chunks larger than what's currently used.
     */
    private static void inspectMemoryComponent() {
        MemoryMXBean memory = ManagementFactory.getMemoryMXBean();

        System.out.println("--- Memory Component ---");
        MemoryUsage heap    = memory.getHeapMemoryUsage();
        MemoryUsage nonHeap = memory.getNonHeapMemoryUsage();

        // init      = amount JVM requests from OS at startup (-Xms)
        // used      = amount currently used by live objects
        // committed = amount currently guaranteed available from OS
        // max       = maximum the JVM will ever use (-Xmx), -1 = unlimited
        System.out.printf("Heap    — init: %,d | used: %,d | committed: %,d | max: %,d%n",
                heap.getInit(), heap.getUsed(), heap.getCommitted(), heap.getMax());
        System.out.printf("NonHeap — init: %,d | used: %,d | committed: %,d | max: %,d%n",
                nonHeap.getInit(), nonHeap.getUsed(), nonHeap.getCommitted(), nonHeap.getMax());
        System.out.println();
    }

    /**
     * GarbageCollectorMXBean: one bean per GC algorithm active in this JVM.
     *
     * Modern JVMs run TWO collectors:
     *   1. Minor (Young) GC — fast, frequent, collects Eden/Survivor spaces
     *   2. Major (Old) GC  — slower, less frequent, collects Old generation
     *
     * EDGE CASE: with G1GC (default in Java 9+) you may see only
     * "G1 Young Generation" and "G1 Old Generation".
     */
    private static void inspectGarbageCollectors() {
        System.out.println("--- Garbage Collector Components ---");
        List<GarbageCollectorMXBean> gcBeans = ManagementFactory.getGarbageCollectorMXBeans();

        for (GarbageCollectorMXBean gc : gcBeans) {
            System.out.printf("GC Name         : %-30s | Collections: %d | Time(ms): %d%n",
                    gc.getName(), gc.getCollectionCount(), gc.getCollectionTime());
        }
        System.out.println();
    }

    /**
     * ThreadMXBean: the JVM's thread management component.
     *
     * EDGE CASE: Virtual threads (Java 21 Project Loom) don't show up
     * here unless they're mounted on a platform thread.
     */
    private static void inspectThreadComponent() {
        ThreadMXBean threads = ManagementFactory.getThreadMXBean();

        System.out.println("--- Thread Component ---");
        System.out.println("Live Threads    : " + threads.getThreadCount());
        System.out.println("Daemon Threads  : " + threads.getDaemonThreadCount());
        System.out.println("Peak Threads    : " + threads.getPeakThreadCount());
        System.out.println("Total Started   : " + threads.getTotalStartedThreadCount());
        System.out.println();
    }

    /**
     * ClassLoadingMXBean: tracks the class loader subsystem activity.
     *
     * EDGE CASE: loaded != total started classes. Classes can be
     * UNLOADED by the JVM when their ClassLoader is GC'd. This is
     * common in app servers with hot-deploy (e.g., Tomcat).
     */
    private static void inspectClassLoadingComponent() {
        ClassLoadingMXBean classLoading = ManagementFactory.getClassLoadingMXBean();

        System.out.println("--- Class Loading Component ---");
        System.out.println("Loaded Classes  : " + classLoading.getLoadedClassCount());
        System.out.println("Unloaded Classes: " + classLoading.getUnloadedClassCount());
        System.out.println("Total Loaded    : " + classLoading.getTotalLoadedClassCount());
        System.out.println();
    }

    /**
     * OperatingSystemMXBean: the JVM's view of the underlying OS.
     *
     * EDGE CASE: getSystemLoadAverage() returns -1.0 on Windows
     * because Windows does not expose load average natively.
     */
    private static void inspectOperatingSystemComponent() {
        OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();

        System.out.println("--- Operating System Component ---");
        System.out.println("OS Name         : " + os.getName());
        System.out.println("OS Version      : " + os.getVersion());
        System.out.println("Architecture    : " + os.getArch());
        System.out.println("Available CPUs  : " + os.getAvailableProcessors());
        System.out.printf("System Load Avg : %.2f%n", os.getSystemLoadAverage());
        System.out.println();
    }

    /**
     * CompilationMXBean: exposes the JIT compiler component.
     *
     * EDGE CASE: isCompilationTimeMonitoringSupported() may return
     * false on some JVM implementations (e.g. J9/OpenJ9).
     */
    private static void inspectCompilationComponent() {
        CompilationMXBean compilation = ManagementFactory.getCompilationMXBean();

        System.out.println("--- JIT Compiler Component ---");
        System.out.println("Compiler Name   : " + compilation.getName());

        if (compilation.isCompilationTimeMonitoringSupported()) {
            System.out.println("Compile Time(ms): " + compilation.getTotalCompilationTime());
        } else {
            System.out.println("Compile Time    : (monitoring not supported on this JVM)");
        }
        System.out.println();
    }
}