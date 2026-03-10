package com.mehul.ch01.security;

/**
 * ============================================================
 * Section 1.9 — Java Security Model
 * ============================================================
 *
 * Java's security model has three historical pillars:
 *
 *   1. Class Loader isolation  — prevents untrusted code from replacing
 *                                core JDK classes (covered in 1.7)
 *   2. Bytecode Verifier       — validates loaded bytecode before execution
 *   3. SecurityManager         — DEPRECATED Java 17, REMOVED Java 21
 *
 * Modern security in Java 21 relies on:
 *   - The Module System (Java 9+) for encapsulation
 *   - OS-level sandboxing / containers for process isolation
 */
public class SecurityModelDemo {

    public static void run() {
        System.out.println("=== 1.9 Java Security Model ===\n");

        explainSecurityLayers();
        demonstrateBytecodeVerifier();
        explainSecurityManagerDeprecation();
        demonstrateModuleSystemSecurity();
    }

    private static void explainSecurityLayers() {
        System.out.println("--- Security Architecture Layers ---");
        System.out.println("""
            Java's defence-in-depth security model (Java 21):
            
            Layer 1 — Language Safety
              • Strong typing prevents invalid memory access
              • No pointer arithmetic (unlike C/C++)
              • Array bounds checked at runtime → ArrayIndexOutOfBoundsException
              • Null safety enforced at runtime  → NullPointerException
            
            Layer 2 — Bytecode Verifier (still active in Java 21)
              • Every .class file is verified before execution
              • Checks: valid opcodes, type consistency, stack integrity
              • Prevents crafted bytecode from corrupting the JVM
            
            Layer 3 — ClassLoader Isolation
              • Parent delegation prevents core class replacement
              • Separate namespaces per ClassLoader
            
            Layer 4 — Module System (Java 9+, REPLACES SecurityManager)
              • Strong encapsulation: internal packages inaccessible by default
              • Modules explicitly declare what they export and what they depend on
            
            Layer 5 — SecurityManager (REMOVED in Java 21)
              • Was: policy-based access control
              • Now: use OS sandboxing, containers, or the module system
            """);
    }

    /**
     * The Bytecode Verifier catches type violations that the compiler
     * might miss (e.g., hand-crafted bytecode). It protects against
     * type confusion attacks before any code executes.
     */
    private static void demonstrateBytecodeVerifier() {
        System.out.println("--- Bytecode Verifier ---");
        System.out.println("""
            The JVM verifies EVERY loaded class file before execution.
            
            What the verifier checks:
              ✓ All opcodes are valid and used correctly
              ✓ Operand stack never underflows or overflows
              ✓ Local variable types are consistent with usage
              ✓ Field and method access obeys visibility rules
              ✓ Final fields are not written after construction
            
            Example — type confusion attack (rejected by verifier):
              Hand-crafted bytecode:
                astore_1   // stores a String reference in slot 1
                iload_1    // tries to load slot 1 as an int
              → VerifyError: "Bad type on operand stack"
            
            Java is safe running untrusted .class files because the
            verifier rejects malformed bytecode before it ever executes.
            """);
    }

    /**
     * SecurityManager deprecation: understanding WHY it was removed
     * demonstrates deep JVM knowledge.
     */
    private static void explainSecurityManagerDeprecation() {
        System.out.println("--- SecurityManager: Deprecation & Removal History ---");
        System.out.println("""
            Timeline:
              Java 1.0  (1996) — SecurityManager introduced
              Java 2    (1998) — Code source + permission model
              Java 17   (2021) — DEPRECATED (JEP 411) — "for removal"
              Java 21   (2023) — REMOVED
            
            WHY it was removed:
              1. Performance — every File.read(), network call, reflection op
                 went through SecurityManager.checkXxx(). Even when null,
                 the check code path still had overhead.
            
              2. Correctness — writing a correct policy was extremely hard.
                 Missing one doPrivileged() block would break legitimate code.
            
              3. Neglect — 99%+ of Java apps never used it; JDK team couldn't
                 fix bugs without risking the rare users who did.
            
              4. Better alternatives:
                 • Java Module System  → compile-time + load-time encapsulation
                 • OS sandboxing       → seccomp, AppArmor, SELinux
                 • Containers/Docker   → process-level isolation
            
            Modern recommendation:
              Do NOT use SecurityManager in Java 21+.
              Use the module system for encapsulation.
              Use containers/OS for process isolation.
            """);
    }

    /**
     * Demonstrates the Module System as the modern security mechanism.
     */
    private static void demonstrateModuleSystemSecurity() {
        System.out.println("--- Module System: Modern Java Security ---");

        Module currentModule = SecurityModelDemo.class.getModule();
        System.out.println("Current module  : " + currentModule);
        System.out.println("Is named module : " + currentModule.isNamed());

        Module javaBase = String.class.getModule();
        System.out.println("\njava.base module: " + javaBase);
        System.out.println("java.lang open? : " + javaBase.isOpen("java.lang"));

        System.out.println("""
            
            Module System enforcement example:
              // module-info.java
              module com.mehul.myapp {
                  exports com.mehul.myapp.api;    // only this package is visible
                  // com.mehul.myapp.internal      ← invisible to all other modules
              }
            
            Without --add-opens, reflective access to unexported packages
            throws InaccessibleObjectException — enforced by the JVM at
            load time, not at runtime like SecurityManager was.
            """);
    }
}