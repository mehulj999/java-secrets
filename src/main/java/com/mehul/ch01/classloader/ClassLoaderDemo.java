package com.mehul.ch01.classloader;

/**
 * ============================================================
 * Section 1.7 — Java Class Loaders
 * ============================================================
 *
 * The Class Loader is the JVM subsystem responsible for finding,
 * loading, linking, and initialising .class files into memory.
 *
 * HIERARCHY (Parent Delegation Model):
 *
 *   Bootstrap ClassLoader  (native C++, loads java.*, returns null in Java API)
 *         ↑ parent
 *   Platform ClassLoader   (Java 9+, loads java.se.*)
 *         ↑ parent
 *   Application ClassLoader (loads your app's classpath)
 *         ↑ parent
 *   Custom ClassLoaders    (your own implementations)
 *
 * PARENT DELEGATION RULE:
 *   A ClassLoader FIRST asks its parent. Only if the parent cannot
 *   find the class does the child attempt to load it.
 *   This prevents user code from overriding java.lang.String, etc.
 *
 * CRITICAL EDGE CASE — ClassLoader Isolation:
 *   Two ClassLoaders loading the same .class file produce DIFFERENT
 *   Class objects. instanceof, casts, and static fields all break
 *   across loader boundaries. This is how Tomcat, OSGi, and
 *   hot-deploy systems work.
 */
public class ClassLoaderDemo {

    public static void run() {
        System.out.println("=== 1.7 Class Loaders ===\n");

        demonstrateLoaderHierarchy();
        demonstrateParentDelegation();
        demonstrateCustomClassLoader();
        demonstrateClassLoaderIsolationEdgeCase();
    }

    /**
     * Shows the three built-in ClassLoader levels in Java 9+.
     */
    private static void demonstrateLoaderHierarchy() {
        System.out.println("--- 1.7.2 ClassLoader Hierarchy ---");

        ClassLoader appLoader = ClassLoaderDemo.class.getClassLoader();
        System.out.println("Application ClassLoader : " + appLoader);
        System.out.println("  class               : " + appLoader.getClass().getName());

        ClassLoader platformLoader = appLoader.getParent();
        System.out.println("\nPlatform ClassLoader    : " + platformLoader);

        ClassLoader bootstrapLoader = platformLoader.getParent();
        // EDGE CASE: Bootstrap ClassLoader returns NULL — it is native C++ code
        System.out.println("\nBootstrap ClassLoader   : " + bootstrapLoader);
        System.out.println("  → null = Bootstrap (native C++, not a Java object)\n");
    }

    /**
     * Demonstrates that parent delegation protects core Java classes.
     * java.lang.String is ALWAYS loaded by Bootstrap — regardless of
     * what's on the classpath.
     */
    private static void demonstrateParentDelegation() {
        System.out.println("--- 1.7.1 Parent Delegation ---");

        // Core JDK class — always loaded by Bootstrap (null)
        ClassLoader stringLoader = String.class.getClassLoader();
        System.out.println("String.class loaded by    : " + stringLoader + " (null = Bootstrap)");

        // Your own class — loaded by Application ClassLoader
        ClassLoader myLoader = ClassLoaderDemo.class.getClassLoader();
        System.out.println("ClassLoaderDemo loaded by : " + myLoader);

        System.out.println("""
            
            Security guarantee:
            Even if you put a class named 'java.lang.String' on the classpath,
            parent delegation ensures Bootstrap always wins.
            Your fake String is NEVER loaded.
            """);
    }

    /**
     * A custom ClassLoader that intercepts class loading.
     * This is how frameworks like Spring generate proxy classes,
     * and how JVM agents inject instrumented bytecode.
     */
    private static void demonstrateCustomClassLoader() {
        System.out.println("--- Custom ClassLoader ---");

        ClassLoader customLoader = new ClassLoader(ClassLoaderDemo.class.getClassLoader()) {
            @Override
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                System.out.println("  [CustomLoader] findClass called for: " + name);
                // In real usage: fetch bytes from network, DB, encrypted store, etc.
                return super.findClass(name);
            }
        };

        System.out.println("Custom ClassLoader created : " + customLoader);
        System.out.println("Custom loader's parent     : " + customLoader.getParent());

        try {
            // Parent delegation kicks in — parent finds ArrayList, so findClass() is NOT called
            Class<?> loaded = customLoader.loadClass("java.util.ArrayList");
            System.out.println("Loaded class               : " + loaded.getName());
            System.out.println("  Actually loaded by       : " + loaded.getClassLoader());
            System.out.println("  → Parent delegation worked — Bootstrap loaded it, not our loader\n");
        } catch (ClassNotFoundException e) {
            System.out.println("Failed: " + e.getMessage());
        }
    }

    /**
     * THE CRITICAL EDGE CASE: ClassLoader Isolation Breaks instanceof
     *
     * Two ClassLoader instances loading the same .class file → two
     * completely different types in the JVM's view.
     *
     *   classFromA == classFromB           → FALSE
     *   classFromB.isInstance(objFromA)    → FALSE  (instanceof fails!)
     *   static fields                      → exist TWICE (one per loader)
     *   Singleton pattern                  → BROKEN (one "singleton" per loader)
     *
     * This is INTENTIONAL — it's the mechanism behind:
     *   ✓ Tomcat per-webapp isolation (app A's Log4j v1 ≠ app B's Log4j v2)
     *   ✓ OSGi bundle isolation
     *   ✓ Hot-deploy: new ClassLoader = fresh bytecode; old one GC'd
     */
    private static void demonstrateClassLoaderIsolationEdgeCase() {
        System.out.println("--- EDGE CASE: ClassLoader Isolation ---");

        System.out.println("""
            Two ClassLoader instances loading the same .class file:
            
              Class<?> classFromA = loaderA.loadClass("com.example.MyClass");
              Class<?> classFromB = loaderB.loadClass("com.example.MyClass");
              
              classFromA == classFromB                 → FALSE
              classFromA.equals(classFromB)            → FALSE
              
              Object obj = classFromA.getConstructor().newInstance();
              classFromB.isInstance(obj)               → FALSE  ← instanceof fails!
            
            IMPLICATIONS:
              ✗ Singleton broken: each loader has its own static INSTANCE
              ✗ Casts throw ClassCastException across loader boundaries
              ✓ Tomcat exploits this: webapps share the JVM but have
                  isolated class namespaces — no version conflicts
            """);

        ClassLoader loader1 = new IsolatedLoader("Loader-1");
        ClassLoader loader2 = new IsolatedLoader("Loader-2");

        System.out.println("Loader-1 identity : " + System.identityHashCode(loader1));
        System.out.println("Loader-2 identity : " + System.identityHashCode(loader2));
        System.out.println("Same loader?      : " + (loader1 == loader2));
        System.out.println("→ Two separate loaders = two separate class namespaces\n");
    }

    /** Named ClassLoader subclass to demonstrate identity */
    private static class IsolatedLoader extends ClassLoader {
        private final String name;

        IsolatedLoader(String name) {
            super(ClassLoaderDemo.class.getClassLoader());
            this.name = name;
        }

        @Override
        public String toString() {
            return "IsolatedLoader[" + name + "]";
        }
    }
}