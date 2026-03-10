package com.mehul.ch01;

import com.mehul.ch01.bytecode.BytecodeDemo;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("1.3 Java Bytecode")
class BytecodeDemoTest {

    @Test
    @DisplayName("Constant folding: compile-time arithmetic equals equivalent literal")
    void constantFoldingProducesCorrectResult() {
        int folded  = 2 * 3 * 7;
        int literal = 42;
        assertEquals(literal, folded, "Constant folding should produce identical result to literal");
    }

    @Test
    @DisplayName("String constant folding: two final strings concatenate to a single interned literal")
    void stringConstantFolding() {
        final String A = "Hello";
        final String B = " World";
        String folded = A + B;
        // Both final → compile-time fold → same interned object as the literal
        assertSame("Hello World", folded,
            "Concatenation of two final String constants should be folded to an interned literal");
    }

    @Test
    @DisplayName("Runtime string concatenation produces correct value but not interned")
    void runtimeConcatenationNotInterned() {
        String a = new String("Hello"); // force runtime string
        String b = " World";
        String result = a + b;
        assertEquals("Hello World", result);
        assertNotSame("Hello World", result,
            "Runtime concatenation should NOT produce the same reference as an interned literal");
    }

    @Test
    @DisplayName(".class file magic number is 0xCAFEBABE")
    void classMagicNumber() throws Exception {
        Class<?> target = BytecodeDemo.class;
        String path = target.getName().replace('.', '/') + ".class";

        try (var stream = target.getClassLoader().getResourceAsStream(path)) {
            assertNotNull(stream, "Should be able to load .class bytes from classpath");
            byte[] bytes = stream.readAllBytes();
            assertEquals((byte) 0xCA, bytes[0]);
            assertEquals((byte) 0xFE, bytes[1]);
            assertEquals((byte) 0xBA, bytes[2]);
            assertEquals((byte) 0xBE, bytes[3]);
        }
    }

    @Test
    @DisplayName(".class file major version matches Java 21 (65)")
    void classMajorVersion() throws Exception {
        Class<?> target = BytecodeDemo.class;
        String path = target.getName().replace('.', '/') + ".class";

        try (var stream = target.getClassLoader().getResourceAsStream(path)) {
            assertNotNull(stream);
            byte[] bytes = stream.readAllBytes();
            int majorVersion = ((bytes[6] & 0xFF) << 8) | (bytes[7] & 0xFF);
            assertEquals(65, majorVersion,
                "Java 21 should compile to major version 65, got: " + majorVersion);
        }
    }

    @Test
    @DisplayName("Integer overflow wraps around (bytecode iadd has no overflow check)")
    void integerOverflowWrapsAround() {
        int overflowed = Integer.MAX_VALUE + 1;
        assertEquals(Integer.MIN_VALUE, overflowed,
            "Integer overflow should wrap to MIN_VALUE — JVM bytecode has no overflow guard");
    }

    @Test
    @DisplayName("Long arithmetic uses 64-bit precision (ladd, not iadd)")
    void longArithmeticUses64Bits() {
        long result = (long) Integer.MAX_VALUE + 1L;
        assertEquals(2_147_483_648L, result,
            "Long addition should not overflow where int would");
    }
}
