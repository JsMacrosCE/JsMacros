package com.jsmacrosce.jsmacros.graal.language.impl;

import org.graalvm.polyglot.Context;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GraalScriptJsonTest {
    private static Context context() {
        return contextBuilder().build();
    }

    private static Context withoutForeignObjectPrototype() {
        return contextBuilder()
                .option("js.foreign-object-prototype", "false")
                .build();
    }

    private static Context.Builder contextBuilder() {
        return Context.newBuilder("js")
                .allowAllAccess(true)
                .allowNativeAccess(true)
                .allowExperimentalOptions(true)
                .allowHostClassLookup(name -> true)
                .option("engine.WarnInterpreterOnly", "false");
    }

    @Test
    public void serializesJavaMapsAndNestedValuesAsJsonObjects() {
        Map<String, Object> nested = new LinkedHashMap<>();
        nested.put("dirt", 3);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("stone", 5);
        map.put("nested", nested);
        map.put("slots", new int[]{1, 2, 3});
        map.put("names", List.of("a", "b"));
        map.put("__proto__", "safe");
        map.put("entrySet", "map key, not a method");

        try (Context context = context()) {
            GraalScriptJson.install(context);
            context.getBindings("js").putMember("javaMap", map);
            assertEquals(
                    "{\"stone\":5,\"nested\":{\"dirt\":3},\"slots\":[1,2,3],\"names\":[\"a\",\"b\"],\"__proto__\":\"safe\",\"entrySet\":\"map key, not a method\"}",
                    context.eval("js", "JSON.stringify(javaMap)").asString()
            );
        }
    }

    @Test
    public void convertsNonStringMapKeysToStrings() {
        Map<Integer, String> map = new LinkedHashMap<>();
        map.put(1, "one");
        map.put(2, "two");

        try (Context context = context()) {
            GraalScriptJson.install(context);
            context.getBindings("js").putMember("javaMap", map);
            assertEquals("{\"1\":\"one\",\"2\":\"two\"}", context.eval("js", "JSON.stringify(javaMap)").asString());
        }
    }

    @Test
    public void leavesNativeJavaScriptMapsUnchanged() {
        try (Context context = context()) {
            GraalScriptJson.install(context);
            assertEquals("{}", context.eval("js", "JSON.stringify(new Map([['a', 1]]))").asString());
            assertEquals("undefined", context.eval("js", "typeof (new Map()).toJSON").asString());
        }
    }

    @Test
    public void preservesJsonFormattingAndReplacers() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("stone", 5);

        try (Context context = context()) {
            GraalScriptJson.install(context);
            context.getBindings("js").putMember("javaMap", map);
            assertEquals(
                    "{\"stone\":99}",
                    context.eval("js", "JSON.stringify(javaMap, (key, value) => key === 'stone' ? 99 : value)").asString()
            );
            assertEquals(
                    "{\n  \"stone\": 5\n}",
                    context.eval("js", "JSON.stringify(javaMap, null, 2)").asString()
            );
        }
    }

    @Test
    public void skipsInstallWhenForeignPrototypesAreDisabled() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("stone", 5);

        try (Context context = withoutForeignObjectPrototype()) {
            GraalScriptJson.install(context);
            context.getBindings("js").putMember("javaMap", map);
            assertEquals("{}", context.eval("js", "JSON.stringify(javaMap)").asString());
        }
    }
}
