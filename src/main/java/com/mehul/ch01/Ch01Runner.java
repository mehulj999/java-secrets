package com.mehul.ch01;

import com.mehul.ch01.jvm.JvmComponentsDemo;
import com.mehul.ch01.jvm.JvmLifecycleDemo;
import com.mehul.ch01.bytecode.BytecodeDemo;
import com.mehul.ch01.classloader.ClassLoaderDemo;
import com.mehul.ch01.memory.MemoryModelDemo;
import com.mehul.ch01.security.SecurityModelDemo;
import com.mehul.ch01.platform.PlatformIndependenceDemo;

/**
 * ============================================================
 * Chapter 1 — Understanding Java Architecture
 * Main Demo Runner
 * ============================================================
 *
 * Run with:
 *   ./gradlew run
 *
 * Or from IntelliJ:
 *   Right-click Ch01Runner → Run 'Ch01Runner.main()'
 *
 * Shutdown hook output appears AFTER "=== END ===" because
 * hooks run during JVM shutdown, after main() returns.
 */
public class Ch01Runner {

    public static void main(String[] args) {
        printBanner();

        separator("1.2 JVM Components & Lifecycle");
        JvmComponentsDemo.run();
        JvmLifecycleDemo.run();

        separator("1.3 Java Bytecode");
        BytecodeDemo.run();

        separator("1.7 Class Loaders");
        ClassLoaderDemo.run();

        separator("1.8 Java Memory Model");
        MemoryModelDemo.run();

        separator("1.9 Security Model");
        SecurityModelDemo.run();

        separator("1.10 Platform Independence");
        PlatformIndependenceDemo.run();

        printEnd();
        // Shutdown hooks registered in JvmLifecycleDemo.run() fire here
    }

    private static void printBanner() {
        System.out.println("""
            ╔══════════════════════════════════════════════════════╗
            ║        Java Secrets — Chapter 1                      ║
            ║        Understanding Java Architecture               ║
            ║        Based on: Java Secrets by Alex Harrison       ║
            ╚══════════════════════════════════════════════════════╝
            """);
    }

    private static void separator(String title) {
        System.out.println("\n" + "─".repeat(60));
        System.out.println("  SECTION: " + title);
        System.out.println("─".repeat(60) + "\n");
    }

    private static void printEnd() {
        System.out.println("""
            
            ╔══════════════════════════════════════════════════════╗
            ║  Chapter 1 demos complete.                           ║
            ║  Watch below for shutdown hook output...             ║
            ╚══════════════════════════════════════════════════════╝
            """);
    }
}