# Java Secrets — Study Project

> Based on *Java Secrets* by Alex Harrison

This repository is a structured, hands-on exploration of advanced Java internals.
Each chapter lives as a package under `src/main/java/com/mehul/`, containing:

- **Runnable demos** with deep dives and edge cases
- **JUnit 5 tests** that verify observable JVM behaviour
- **A `ChXXRunner.java`** entry point per chapter
- **Inline comments** explaining every non-obvious concept

---

## Project Structure

```
java-secrets/
├── build.gradle
├── settings.gradle
├── README.md
└── src/
    ├── main/java/com/mehul/
    │   ├── ch01/          ✅ Java Architecture
    │   ├── ch02/          🔜 Memory Management & GC
    │   └── ch03/          🔜 Threading & Concurrency
    └── test/java/com/mehul/
        ├── ch01/
        ├── ch02/
        └── ch03/
```

---

## Prerequisites

| Tool    | Version  |
|---------|----------|
| Java    | 21       |
| Gradle  | 8.x      |
| IDE     | IntelliJ IDEA |

---

## How to Run

```bash
# Run Chapter 1 demos
./gradlew run

# Run all tests
./gradlew test
```

### IntelliJ Setup
1. `File → Open` → select the root `java-secrets/` folder
2. IntelliJ detects the Gradle build automatically
3. Set Project SDK to Java 21 under `File → Project Structure`
4. Run `Ch01Runner` directly from the editor

---

## Chapters

| Chapter | Topic | Status |
|---------|-------|--------|
| [ch01](./src/main/java/com/mehul/ch01/) | Java Architecture | ✅ Active |
| ch02 | Memory Management & GC | 🔜 Planned |
| ch03 | Threading & Concurrency | 🔜 Planned |