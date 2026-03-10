package com.mehul.ch01.jvm;

/**
 * ============================================================
 * Section 1.2.2 — JVM Lifecycle
 * ============================================================
 *
 * The JVM lifecycle has four distinct phases:
 *
 *  1. STARTUP         — JVM process launched, main ClassLoader initialised
 *  2. INITIALISATION  — static initialisers run, main() called
 *  3. EXECUTION       — application runs (threads, GC, JIT all active)
 *  4. SHUTDOWN        — triggered by System.exit(), last non-daemon thread
 *                       finishing, or signal (SIGTERM/SIGINT)
 *
 * TWO SHUTDOWN PATHS:
 *   System.exit(code)   → orderly shutdown → runs shutdown hooks → terminates
 *   Runtime.halt(code)  → FORCED shutdown  → skips ALL hooks   → terminates immediately
 *
 * EDGE CASE: halt() is the only escape if a shutdown hook itself hangs.
 */
public class JvmLifecycleDemo {

    public static void run() {
        System.out.println("=== 1.2.2 JVM Lifecycle ===\n");

        demonstrateShutdownHooks();
        demonstrateHookOrdering();
        demonstrateHookEdgeCases();
    }

    /**
     * Shutdown hooks are threads registered with the JVM that run
     * when the JVM begins its orderly shutdown sequence.
     * They run CONCURRENTLY with each other (not sequentially).
     */
    private static void demonstrateShutdownHooks() {
        Runtime runtime = Runtime.getRuntime();

        System.out.println("--- Registering Shutdown Hooks ---");
        System.out.println("Hooks run when this JVM shuts down — watch for output after '=== END ==='.\n");

        // Simulates a database connection pool cleanup
        runtime.addShutdownHook(new Thread(() ->
                System.out.println("[HOOK] Database connection pool closed."),
                "db-cleanup-hook"));

        // Simulates flushing an in-memory metrics buffer
        runtime.addShutdownHook(new Thread(() ->
                System.out.println("[HOOK] Metrics buffer flushed to disk."),
                "metrics-flush-hook"));

        // Simulates releasing a file lock
        runtime.addShutdownHook(new Thread(() ->
                System.out.println("[HOOK] File lock released."),
                "file-lock-hook"));

        System.out.println("3 shutdown hooks registered.\n");
    }

    /**
     * EDGE CASE: Hook execution ORDER is NOT guaranteed.
     * The JVM runs hooks in parallel — you cannot rely on hook A
     * completing before hook B. If ordering matters, use a single
     * hook that coordinates internally.
     */
    private static void demonstrateHookOrdering() {
        System.out.println("--- Hook Ordering Warning ---");
        System.out.println("""
            IMPORTANT: Shutdown hooks run CONCURRENTLY, not in registration order.
            
            BAD pattern (assumes order):
              hook1: closes DB connection
              hook2: flushes cache TO the DB  ← may run before hook1!
            
            GOOD pattern (single coordinating hook):
              hook1: flushes cache, THEN closes DB connection
            """);
    }

    /**
     * EDGE CASE: You CANNOT register a new shutdown hook from within
     * a running shutdown hook — throws IllegalStateException.
     * Also shown: removing a hook before it fires.
     */
    private static void demonstrateHookEdgeCases() {
        System.out.println("--- Hook Edge Cases ---");

        Runtime runtime = Runtime.getRuntime();

        Thread conditionalHook = new Thread(() ->
                System.out.println("[HOOK] Conditional cleanup — you should NEVER see this!"),
                "conditional-hook"
        );

        runtime.addShutdownHook(conditionalHook);

        // Remove the hook — e.g. because the resource was never acquired
        boolean removed = runtime.removeShutdownHook(conditionalHook);
        System.out.println("Conditional hook removed successfully: " + removed);

        System.out.println("""
            
            Runtime.halt() vs System.exit():
            ─────────────────────────────────────────────────
            System.exit(0)   → Orderly. Runs hooks. Finalizers optional.
            Runtime.halt(0)  → Forced.  Skips ALL hooks. Instant termination.
            
            halt() use cases:
              • JVM crash/OOM handler — hooks might themselves OOM
              • Deadlocked shutdown hook — must force-exit
              • Security: prevent hooks from leaking data on attack
            """);
    }
}