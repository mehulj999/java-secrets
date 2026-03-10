package com.mehul.ch01;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("1.9 Security Model & 1.10 Platform Independence")
class SecurityAndPlatformTest {

    @Test
    @DisplayName("SecurityManager is null in Java 21 (removed)")
    @SuppressWarnings("removal")
    void securityManagerIsNull() {
        assertNull(System.getSecurityManager(),
            "SecurityManager should be null in Java 21 — removed by JEP 411");
    }

    @Test
    @DisplayName("java.lang package is not open for deep reflection (module encapsulation)")
    void javaLangNotOpenForDeepReflection() {
        Module javaBase = String.class.getModule();
        assertFalse(javaBase.isOpen("java.lang", SecurityAndPlatformTest.class.getModule()),
            "java.lang should NOT be open for deep reflection to unnamed modules");
    }

    @Test
    @DisplayName("java.lang package IS exported (accessible at compile/link time)")
    void javaLangIsExported() {
        assertTrue(String.class.getModule().isExported("java.lang"),
            "java.lang must be exported — it's the core Java API");
    }

    @Test
    @DisplayName("Array access beyond bounds throws ArrayIndexOutOfBoundsException")
    void arrayBoundsChecked() {
        int[] arr = new int[3];
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> { int x = arr[5]; });
    }

    @Test
    @DisplayName("Null dereference throws NullPointerException")
    void nullDereferenceThrows() {
        assertThrows(NullPointerException.class, () -> { String s = null; s.length(); });
    }

    @Test
    @DisplayName("java.version system property is available")
    void javaVersionPropertyAvailable() {
        String version = System.getProperty("java.version");
        assertNotNull(version);
        assertFalse(version.isBlank());
    }

    @Test
    @DisplayName("os.name system property is available")
    void osNamePropertyAvailable() {
        assertNotNull(System.getProperty("os.name"));
    }

    @Test
    @DisplayName("File.separator is '/' or '\\'")
    void fileSeparatorIsKnownValue() {
        String sep = java.io.File.separator;
        assertTrue("/".equals(sep) || "\\".equals(sep),
            "File separator must be '/' or '\\\\', got: " + sep);
    }

    @Test
    @DisplayName("Path.of() uses platform-native separator")
    void pathOfCreatesNativePath() {
        java.nio.file.Path path = java.nio.file.Path.of("a", "b", "c");
        assertTrue(path.toString().contains(java.io.File.separator),
            "Path.of() should use platform-native separator, got: " + path);
    }

    @Test
    @DisplayName("UTF-8 encode and decode is round-trip stable")
    void utf8RoundTrip() {
        String original = "Hello, 世界! 🌍";
        byte[] bytes  = original.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String decoded = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
        assertEquals(original, decoded, "UTF-8 encode+decode must be a perfect round-trip");
    }
}
