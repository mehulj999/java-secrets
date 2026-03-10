package com.mehul.ch01.platform;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/**
 * ============================================================
 * Section 1.10 — Java Platform Independence
 * ============================================================
 *
 * "Write Once, Run Anywhere" (WORA) works because Java compiles
 * to BYTECODE (not native machine code). The JVM on each platform
 * translates that same bytecode to native instructions.
 *
 * CAVEATS — Platform independence is NOT absolute:
 *   1. Native code (JNI/JNA) breaks WORA
 *   2. File path separators: '/' Unix vs '\' Windows
 *   3. Line endings: '\n' Unix vs '\r\n' Windows
 *   4. Default charset can vary — always specify explicitly
 */
public class PlatformIndependenceDemo {

    public static void run() {
        System.out.println("=== 1.10 Platform Independence ===\n");

        showPlatformProperties();
        showPlatformDifferences();
        demonstratePortablePractices();
    }

    private static void showPlatformProperties() {
        System.out.println("--- Current Platform via System.getProperty() ---");

        String[] keys = {
                "os.name", "os.version", "os.arch",
                "java.version", "java.vendor", "java.home",
                "file.separator", "path.separator", "line.separator",
                "file.encoding", "user.language", "user.country"
        };

        for (String key : keys) {
            String val = System.getProperty(key);
            if ("line.separator".equals(key)) {
                val = val.replace("\r", "\\r").replace("\n", "\\n");
            }
            System.out.printf("  %-20s = %s%n", key, val);
        }
        System.out.println();
    }

    private static void showPlatformDifferences() {
        System.out.println("--- Platform Portability Pitfalls ---");

        System.out.println("File separator  : '" + java.io.File.separator
                + "'  (/ on Unix, \\ on Windows)");
        System.out.println("Path separator  : '" + java.io.File.pathSeparator
                + "'  (: on Unix, ; on Windows)");

        String ls = System.lineSeparator().replace("\r", "\\r").replace("\n", "\\n");
        System.out.println("Line separator  : '" + ls
                + "'  (\\n on Unix, \\r\\n on Windows)");

        System.out.println("""
            
            Portability rules:
              ✓ Use File.separator or Path API — never hardcode '/' or '\\'
              ✓ Use System.lineSeparator()     — never hardcode '\\n'
              ✓ Use StandardCharsets.UTF_8     — never rely on default charset
              ✓ Use System.getProperty("java.io.tmpdir") — not "/tmp"
              ✓ Avoid JNI/native libs unless absolutely necessary
            """);
    }

    private static void demonstratePortablePractices() {
        System.out.println("--- Portable Code Practices ---");

        // Portable path construction — uses platform-native separator automatically
        Path portablePath = Path.of("config", "app.properties");
        System.out.println("Portable path   : " + portablePath);

        // Portable charset — explicit UTF-8, not platform default
        byte[] bytes = "Hello, 世界! 🌍".getBytes(StandardCharsets.UTF_8);
        String decoded = new String(bytes, StandardCharsets.UTF_8);
        System.out.println("UTF-8 roundtrip : " + decoded);

        // Temp directory — platform neutral
        String tmpDir = System.getProperty("java.io.tmpdir");
        System.out.println("Temp directory  : " + tmpDir);
        System.out.println();
    }
}