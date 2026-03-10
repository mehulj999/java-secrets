package com.mehul.ch01.bytecode;

/**
 * ============================================================
 * Section 1.3 — Java Bytecode
 * ============================================================
 *
 * Java source code (.java) is compiled into BYTECODE (.class files),
 * not native machine code. This is the foundation of Java's
 * platform independence.
 *
 *   Source.java  →  javac  →  Source.class (bytecode)
 *                               ↓
 *                        JVM interprets / JIT compiles
 *                               ↓
 *                        Native machine code executes
 *
 * BYTECODE is a set of instructions for a STACK-BASED virtual machine.
 * Unlike register-based CPUs (x86, ARM), the JVM uses an operand stack
 * to pass values between instructions.
 *
 * Inspect bytecode with: javap -c -verbose ClassName
 */
public class BytecodeDemo {

    public static void run() {
        System.out.println("=== 1.3 Java Bytecode ===\n");

        explainBytecodeInstructions();
        demonstrateStringConcatenationOptimisation();
        demonstrateConstantFolding();
        inspectClassBytesAtRuntime();
    }

    /**
     * 1.3.1 — How Bytecode Works
     *
     * Every Java expression compiles to a sequence of bytecode opcodes.
     * The JVM is STACK-BASED: all operations read/write an operand stack.
     *
     * Example: int result = a + b;
     *   iload_1   // push 'a' onto stack
     *   iload_2   // push 'b' onto stack
     *   iadd      // pop two ints, push their sum
     *   istore_3  // pop result, store into 'result'
     *
     * Prefix legend:
     *   i = int, l = long, f = float, d = double, a = reference
     */
    private static void explainBytecodeInstructions() {
        System.out.println("--- 1.3.1 Bytecode Instructions (Stack Machine) ---");

        int a = 10, b = 20;
        int result = a + b; // compiles to: iload, iload, iadd, istore

        System.out.println("int a=10, b=20; result = a + b → " + result);
        System.out.println("""
            
            Conceptual bytecode for 'int result = a + b':
              iload_1   // stack: [10]
              iload_2   // stack: [10, 20]
              iadd      // stack: [30]   ← pops 2, pushes sum
              istore_3  // stack: []     ← stores 30 into 'result'
            """);

        long longResult = 100L + 200L; // uses ladd, not iadd
        double dblResult = 1.5 + 2.5;  // uses dadd

        System.out.println("long   100L + 200L → " + longResult + "  (uses ladd opcode)");
        System.out.println("double 1.5  + 2.5  → " + dblResult  + "  (uses dadd opcode)");
        System.out.println();
    }

    /**
     * 1.3.2 — Bytecode Optimisation: String Concatenation Evolution
     *
     * Java 1–7:  "a" + "b" → new StringBuilder().append().append().toString()
     * Java 9+:   invokedynamic + StringConcatFactory
     *            The JVM defers concatenation STRATEGY to runtime.
     *            The JIT can choose the most efficient native approach.
     *
     * EDGE CASE: compile-time CONSTANT strings are folded to a single
     * literal — no runtime concatenation at all!
     */
    private static void demonstrateStringConcatenationOptimisation() {
        System.out.println("--- 1.3.2 String Concatenation Bytecode Evolution ---");

        // RUNTIME concatenation → invokedynamic in Java 9+
        String first = "Hello", second = "World";
        String combined = first + ", " + second + "!";
        System.out.println("Runtime concat   : " + combined);
        System.out.println("  → Java 9+ bytecode: invokedynamic #StringConcatFactory");
        System.out.println("  → Strategy chosen at runtime by JIT\n");

        // COMPILE-TIME constant folding — zero runtime cost
        final String A = "Hello";
        final String B = " World";
        String folded = A + B; // compiler folds to "Hello World" — ldc instruction
        System.out.println("Compile-time fold: " + folded);
        System.out.println("  → Bytecode: ldc \"Hello World\"  (single constant load, no concat)\n");
    }

    /**
     * Constant Folding Edge Case
     *
     * javac evaluates any expression made entirely of compile-time
     * constants at compile time. These two are IDENTICAL in bytecode:
     *   int x = 2 * 3 * 7;
     *   int x = 42;
     *
     * Folding only works when ALL operands are compile-time constants.
     * A single variable breaks folding entirely.
     */
    private static void demonstrateConstantFolding() {
        System.out.println("--- Constant Folding Edge Case ---");

        int computed = 2 * 3 * 7; // javac folds → bipush 42
        int literal  = 42;         // same bytecode: bipush 42

        System.out.println("2 * 3 * 7 = " + computed + "  (compiled as: bipush 42)");
        System.out.println("42        = " + literal   + "  (compiled as: bipush 42)");
        System.out.println("Identical bytecode — the multiply never happens at runtime.\n");

        int x = 3;
        int notFolded = 2 * x * 7; // x is variable → cannot fold
        System.out.println("2 * x * 7 = " + notFolded + "  (NOT folded — x is a variable, 2 imul ops at runtime)\n");
    }

    /**
     * Programmatic .class file inspection at runtime.
     *
     * Every .class file begins with the magic number 0xCAFEBABE
     * (bytes 0–3). Bytes 6–7 hold the major version number.
     * Java 21 = major version 65.
     *
     * This is the foundation of:
     *   - Bytecode instrumentation (JaCoCo, profilers)
     *   - Java agents (Spring, Mockito proxy generation)
     *   - Dynamic class generation frameworks
     *
     * EDGE CASE: getResourceAsStream uses '/' separators and requires
     * the ".class" suffix — this is the classpath file path, not the
     * Java class name format.
     */
    private static void inspectClassBytesAtRuntime() {
        System.out.println("--- Runtime .class File Inspection ---");

        Class<?> target = BytecodeDemo.class;
        String resourcePath = target.getName().replace('.', '/') + ".class";

        try (var stream = target.getClassLoader().getResourceAsStream(resourcePath)) {
            if (stream == null) {
                System.out.println("Could not load .class bytes (running from JAR or unusual classloader)");
                return;
            }

            byte[] bytes = stream.readAllBytes();
            System.out.printf("Class file size  : %,d bytes%n", bytes.length);

            // Magic number: first 4 bytes of any valid .class file
            System.out.printf("Magic number     : 0x%02X%02X%02X%02X%n",
                    bytes[0], bytes[1], bytes[2], bytes[3]);
            System.out.println("  → 0xCAFEBABE is the universal Java .class magic number");

            // Major version: bytes 6–7
            // Java 8=52, Java 11=55, Java 17=61, Java 21=65
            int majorVersion = ((bytes[6] & 0xFF) << 8) | (bytes[7] & 0xFF);
            System.out.println("Major version    : " + majorVersion + "  (Java 21 = 65)");
            System.out.println();

        } catch (Exception e) {
            System.out.println("Could not read class bytes: " + e.getMessage());
        }
    }
}