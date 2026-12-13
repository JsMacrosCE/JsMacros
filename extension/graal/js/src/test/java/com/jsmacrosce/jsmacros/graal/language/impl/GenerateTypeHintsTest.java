package com.jsmacrosce.jsmacros.graal.language.impl;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.PolyglotException;
import org.graalvm.polyglot.Source;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class GenerateTypeHintsTest {
    private static final String VANILLA = "type ItemId = 'minecraft:stone';\n";

    @TempDir
    Path project;

    @Test
    void exportsAndRefreshesTheLocalHeader() throws IOException {
        Path headers = createHeaders();
        Path local = headers.resolve("McIdsAndEnums.local.d.ts");

        run(List.of("mod:gear", "minecraft:stone", "mod:gear"), false);
        String first = Files.readString(local);
        assertTrue(first.contains("interface MinecraftRuntimeIds {"));
        assertTrue(first.contains("ItemId:\n        | \"minecraft:stone\"\n        | \"mod:gear\";"));
        assertTrue(first.contains("BlockId:\n        | \"mod:machine\";"));
        assertTrue(first.contains("EntityId:\n        | \"mod:robot\";"));
        assertTrue(first.contains("SoundId:\n        | \"mod:motor\";"));
        assertTrue(first.contains("Bind:\n        | \"mod.\\\"open\\\"\";"));

        run(List.of("other_mod:gear"), false);
        String second = Files.readString(local);
        assertTrue(second.contains("ItemId:\n        | \"other_mod:gear\";"));
        assertFalse(second.contains("\"mod:gear\""));
        assertEquals(VANILLA, Files.readString(headers.resolve("McIdsAndEnums.d.ts")));
        try (var files = Files.list(headers)) {
            assertEquals(2, files.count(), "Temporary files should be removed");
        }
    }

    @Test
    void keepsThePreviousExportIfCollectionFails() throws IOException {
        Path headers = createHeaders();
        Path local = headers.resolve("McIdsAndEnums.local.d.ts");
        run(List.of("mod:gear"), false);
        String previous = Files.readString(local);

        assertThrows(PolyglotException.class, () -> run(List.of(), true));
        assertEquals(previous, Files.readString(local));
    }

    @Test
    void doesNotReplaceAHandwrittenHeader() throws IOException {
        Path local = createHeaders().resolve("McIdsAndEnums.local.d.ts");
        String handwritten = "interface MinecraftRuntimeIds { ItemId: \"mod:custom\"; }\n";
        Files.writeString(local, handwritten);

        assertThrows(PolyglotException.class, () -> run(List.of(), false));
        assertEquals(handwritten, Files.readString(local));
    }

    private Path createHeaders() throws IOException {
        Path headers = Files.createDirectory(project.resolve("headers"));
        Files.writeString(headers.resolve("McIdsAndEnums.d.ts"), VANILLA);
        return headers;
    }

    private void run(List<String> items, boolean fail) throws IOException {
        Path script = Path.of(System.getProperty("jsmacros.test.typeHintsExporter"));
        try (Context context = Context.newBuilder("js").allowAllAccess(true)
                .option("engine.WarnInterpreterOnly", "false").build()) {
            var bindings = context.getBindings("js");
            bindings.putMember("directory", project);
            bindings.putMember("items", items);
            bindings.putMember("bindings", Map.of("mod.\"open\"", "key.keyboard.o"));
            bindings.putMember("fail", fail);
            context.eval("js", """
                    const FS = { open(path) { return { getFile: () => directory.resolve(path).toFile() }; } };
                    const JavaWrapper = { methodToJava(task) { return task; } };
                    const Client = {
                        runOnMainThread(task, awaitCompletion) {
                            if (!awaitCompletion) throw new Error("The exporter must await collection");
                            try { task(); } catch (error) {
                                // The in-game scheduler logs callback errors before releasing the caller.
                            }
                        },
                        getRegistryManager() {
                            return {
                                getItemIds() {
                                    if (fail) throw new Error("Fixture registry is unavailable");
                                    return items;
                                },
                                getBlockIds: () => java.util.List.of("mod:machine"),
                                getEntityTypeIds: () => java.util.List.of("mod:robot"),
                                getSoundEventIds: () => java.util.List.of("mod:motor"),
                            };
                        },
                    };
                    const KeyBind = { getKeyBindings: () => bindings };
                    const Chat = { log() {} };
                    """);
            context.eval(Source.newBuilder("js", script.toFile()).build());
        }
    }
}
