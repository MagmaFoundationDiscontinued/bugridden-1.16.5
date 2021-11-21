package org.magmafoundation.magma.utils;

import java.io.File;
import java.lang.instrument.Instrumentation;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.jar.JarFile;

public class JarLoader {

    private static Instrumentation inst = null;

    public JarLoader() {
    }

    public static void agentmain(final String a, final Instrumentation inst) {
        JarLoader.inst = inst;
    }

    public static void premain(String agentArgs, Instrumentation inst) {
        JarLoader.inst = inst;
    }

    public static void loadJar(File path) throws Exception {
        ClassLoader cl = ClassLoader.getSystemClassLoader();
        if (!path.getName().equals("minecraft_server.1.16.5.jar")) {
            if (!(cl instanceof URLClassLoader)) {
                if (inst == null) {
                    System.exit(1);
                }
                inst.appendToSystemClassLoaderSearch(new JarFile(path));
            } else {
                Method m = URLClassLoader.class.getDeclaredMethod("addURL", URL.class);
                m.setAccessible(true);
                m.invoke((URLClassLoader) cl, path.toURI().toURL());
            }
        }
    }
}
