package com.jsmacrosce.jsmacros.core.extensions;

import com.google.gson.JsonParser;
import com.jsmacrosce.jsmacros.core.event.impl.EventCustom;
import com.jsmacrosce.jsmacros.test.stubs.CoreInstanceCreator;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.jar.JarFile;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;

import static org.junit.jupiter.api.Assertions.*;

class PackagedGraalTest {
    @Test
    void bothLanguagesSuspendThroughThePackagedInstrument() throws Exception {
        Path root = Path.of(System.getProperty("jsmacros.test.profile"));
        try (var files = Files.list(root.resolve("Extensions"))) {
            var jars = files.filter(path -> path.toString().endsWith(".jar")).toList();
            assertEquals(3, jars.size());
            for (var jar : jars) verifyDescriptor(jar);
        }

        ClassLoader parent = Thread.currentThread().getContextClassLoader();
        try {
            var core = CoreInstanceCreator.createIsolatedCore(root.toFile());
            core.extensions.loadExtensions();
            ClassLoader loader = Thread.currentThread().getContextClassLoader();
            assertInstanceOf(ExtensionClassLoader.class, loader);
            assertSame(loader, loader.loadClass("com.jsmacrosce.jsmacros.graal.language.impl.ScriptTaskInstrument").getClassLoader());
            for (String language : new String[]{"js", "py"}) {
                EventCustom result = new EventCustom(core, "result");
                var run = core.exec(language, "Time.sleep(1)\nevent.putString('state', 'resumed')", null, result, null, null);
                run.getLockThread().join(30000);
                assertFalse(run.getLockThread().isAlive(), run::toString);
                assertEquals("resumed", result.getString("state"), () -> language + " " + core.profile.errors);
            }
        } finally {
            Thread.currentThread().setContextClassLoader(parent);
        }
    }

    private static void verifyDescriptor(Path path) throws Exception {
        try (JarFile jar = new JarFile(path.toFile())) {
            var entries = jar.stream().map(ZipEntry::getName).toList();
            var descriptors = entries.stream().filter(n -> n.startsWith("jsmacrosce.ext.") && n.endsWith(".json")).toList();
            assertEquals(1, descriptors.size(), path::toString);
            var embedded = entries.stream().filter(n -> n.startsWith("META-INF/jsmacroscedeps/") && !n.endsWith("/"))
                    .collect(Collectors.toSet());
            assertFalse(embedded.isEmpty());
            try (var input = jar.getInputStream(jar.getEntry(descriptors.getFirst()))) {
                var json = JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8));
                var declared = new HashSet<String>();
                for (var dep : json.getAsJsonObject().getAsJsonArray("dependencies")) {
                    assertTrue(dep.getAsString().endsWith(".jar"));
                    assertTrue(declared.add(dep.getAsString()));
                }
                assertEquals(embedded, declared, path::toString);
            }
        }
    }
}
