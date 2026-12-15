package com.jsmacrosce.jsmacros.graal.language.impl;

import org.graalvm.polyglot.Context;

/**
 * Makes Java maps serialize as JSON objects in JavaScript scripts.
 *
 * <p>GraalJS exposes a Java map as a foreign object whose map entries are not enumerable own
 * properties, so {@code JSON.stringify(javaMap)} normally produces {@code "{}"}. Adding a
 * {@code toJSON} hook to GraalJS's shared foreign-map prototype converts each map's entries into a
 * plain object, including nested maps. Native JavaScript maps keep their standard behavior.
 *
 * <p>The hook relies on GraalJS's foreign-object prototype. Contexts that disable
 * {@code js.foreign-object-prototype} leave it uninstalled.
 */
final class GraalScriptJson {
    private static final String INSTALL_SCRIPT = """
            (() => {
                const prototype = Object.getPrototypeOf(new (Java.type("java.util.HashMap"))());
                // GraalJS gives foreign objects their own prototypes by default. Leave the native
                // JavaScript Map prototype alone if a future runtime shares it with Java maps.
                if (prototype === null || prototype === undefined
                        || prototype === Object.prototype || prototype === Map.prototype) {
                    return;
                }
                Object.defineProperty(prototype, "toJSON", {
                    configurable: true,
                    enumerable: false,
                    writable: true,
                    value: function () {
                        // Use a null-prototype object so a map key such as "__proto__" is data,
                        // not a prototype assignment.
                        const result = Object.create(null);
                        for (const entry of this.entrySet()) {
                            result[String(entry.getKey())] = entry.getValue();
                        }
                        return result;
                    }
                });
            })();
            """;

    private GraalScriptJson() {
    }

    /**
     * Installs the Java-map JSON hook in a JavaScript context. Other languages and contexts with
     * GraalJS's foreign-object prototype disabled are left unchanged.
     *
     * @param context context whose JavaScript host-map prototype should receive the hook
     */
    static void install(Context context) {
        context.eval("js", INSTALL_SCRIPT);
    }
}
