package com.mehul.ch01;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("1.7 Class Loaders")
class ClassLoaderDemoTest {

    @Test
    @DisplayName("Bootstrap ClassLoader for java.lang.String returns null")
    void bootstrapLoaderIsNull() {
        assertNull(String.class.getClassLoader(),
            "String.class.getClassLoader() must be null — loaded by Bootstrap (native C++)");
    }

    @Test
    @DisplayName("Application ClassLoader is not null for user classes")
    void appLoaderNotNull() {
        assertNotNull(ClassLoaderDemoTest.class.getClassLoader(),
            "User-defined classes must have a non-null ClassLoader");
    }

    @Test
    @DisplayName("Application ClassLoader has a parent (Platform ClassLoader)")
    void appLoaderHasParent() {
        ClassLoader app = ClassLoaderDemoTest.class.getClassLoader();
        assertNotNull(app.getParent(), "Application ClassLoader must have a parent");
    }

    @Test
    @DisplayName("Platform ClassLoader's parent is null (Bootstrap is native)")
    void platformLoaderParentIsNull() {
        ClassLoader app      = ClassLoaderDemoTest.class.getClassLoader();
        ClassLoader platform = app.getParent();
        assertNull(platform.getParent(),
            "Platform ClassLoader's parent should be null — Bootstrap is native C++");
    }

    @Test
    @DisplayName("Same class loaded by same loader returns identical Class object")
    void sameLoaderSameClass() {
        assertSame(String.class, String.class,
            "Same class from same loader must return the identical Class object");
    }

    @Test
    @DisplayName("Two separately instantiated ClassLoaders are different objects")
    void twoLoadersAreDifferentObjects() {
        ClassLoader l1 = new ClassLoader(ClassLoader.getSystemClassLoader()) {};
        ClassLoader l2 = new ClassLoader(ClassLoader.getSystemClassLoader()) {};
        assertNotSame(l1, l2);
    }

    @Test
    @DisplayName("ClassLoader can load a standard library class by name")
    void classLoaderCanLoadByName() throws ClassNotFoundException {
        Class<?> cls = ClassLoaderDemoTest.class.getClassLoader()
            .loadClass("java.util.ArrayList");
        assertNotNull(cls);
        assertEquals("java.util.ArrayList", cls.getName());
    }
}
