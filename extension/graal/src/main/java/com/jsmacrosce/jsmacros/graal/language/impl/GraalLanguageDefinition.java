package com.jsmacrosce.jsmacros.graal.language.impl;

import com.jsmacrosce.doclet.DocletIgnore;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Context.Builder;
import org.graalvm.polyglot.Engine;
import org.graalvm.polyglot.Source;
import org.graalvm.polyglot.Value;
import com.jsmacrosce.jsmacros.core.Core;
import com.jsmacrosce.jsmacros.core.config.ScriptTrigger;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.extensions.Extension;
import com.jsmacrosce.jsmacros.core.language.BaseLanguage;
import com.jsmacrosce.jsmacros.core.library.impl.FReflection;
import com.jsmacrosce.jsmacros.core.language.EventContainer;
import com.jsmacrosce.jsmacros.core.library.BaseLibrary;
import com.jsmacrosce.jsmacros.graal.GraalConfig;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@DocletIgnore
public class GraalLanguageDefinition extends BaseLanguage<Context, GraalScriptContext> {
    private static volatile Engine engine = null;
    /**
     * Shared host lookup for Graal contexts, preserving reflection lookup and
     * legacy package aliases while exposing extension-owned adapter dependencies.
     */
    private static final ClassLoader REDIRECTING_CLASS_LOADER = new GraalHostClassLoader(
            FReflection.classLoader,
            GraalLanguageDefinition.class.getClassLoader(),
            FReflection::redirectWagYourTail);

    public GraalLanguageDefinition(Extension extension, Core<?, ?> runner) {
        super(extension, runner);
        getOrCreateEngine(runner);
    }

    public static Engine getOrCreateEngine(Core<?, ?> runner) {
        Engine e = engine;
        if (e != null) return e;

        synchronized (GraalLanguageDefinition.class) {
            if (engine != null) return engine;

            if (useAndroidFallbackRuntime()) {
                runner.profile.LOGGER.info("Android detected; using GraalVM's interpreter-only fallback because its native attach library cannot load there");
            }

            Engine.Builder b = Engine.newBuilder()
                    .option("engine.WarnInterpreterOnly", "false");

            final GraalConfig conf = runner.config.getOptions(GraalConfig.class);
            Map<String, String> options = conf.extraEngineOptions == null ? Map.of() : conf.extraEngineOptions;
            for (Map.Entry<String, String> e2 : options.entrySet()) {
                try {
                    b.option(e2.getKey(), e2.getValue());
                    runner.profile.LOGGER.info("Added GraalVM engine option from config: {} = {}", e2.getKey(), e2.getValue());
                } catch (IllegalArgumentException ex) {
                    runner.profile.logError(new RuntimeException("Invalid GraalVM option: " + e2.getKey() + " = " + e2.getValue(), ex));
                }
            }

            return engine = b.build();
        }
    }

    /**
     * Selects GraalVM's interpreter-only runtime on Android before the engine is created.
     * Android refuses to load the native attach library GraalVM extracts into the user cache, so
     * engine creation fails during startup unless that library is avoided. An explicit
     * {@code truffle.UseFallbackRuntime} setting is left alone.
     *
     * @return whether this call enabled the fallback runtime
     */
    private static boolean useAndroidFallbackRuntime() {
        if (System.getProperty("truffle.UseFallbackRuntime") != null) {
            return false;
        }
        if (System.getenv("ANDROID_ROOT") == null
                && System.getenv("ANDROID_DATA") == null
                && System.getenv("POJAV_NATIVEDIR") == null) {
            return false;
        }
        System.setProperty("truffle.UseFallbackRuntime", "true");
        return true;
    }

    public static void warmUp(Core<?, ?> runner) {
        try {
            GraalConfig config = runner.config.getOptions(GraalConfig.class);
            // Custom options can start instruments (such as the debugger) or change what a
            // language runs at initialization. Leave those setups to the first real script.
            if (hasOptions(config.extraEngineOptions)
                    || System.getProperties().stringPropertyNames().stream().anyMatch(key -> key.startsWith("polyglot."))) {
                return;
            }
            Engine sharedEngine = getOrCreateEngine(runner);
            for (String lang : List.of("js", "python")) {
                Map<String, String> options = config.extraLangOptions == null ? null : config.extraLangOptions.get(lang);
                if (!sharedEngine.getLanguages().containsKey(lang) || hasOptions(options)) {
                    continue;
                }
                try (Context context = contextBuilder(runner, sharedEngine, null, lang, Map.of()).build()) {
                    context.initialize(lang);
                } catch (IOException | RuntimeException | LinkageError failure) {
                    runner.profile.LOGGER.warn("Could not warm up Graal language '{}'; scripts can still initialize it on demand", lang, failure);
                    continue;
                }
                runner.profile.LOGGER.debug("Warmed up Graal language '{}'", lang);
            }
        } catch (RuntimeException | LinkageError failure) {
            runner.profile.LOGGER.warn("Could not warm up the Graal engine; scripts can still initialize it on demand", failure);
        }
    }

    private static boolean hasOptions(Map<String, String> options) {
        return options != null && !options.isEmpty();
    }

    private static Builder contextBuilder(Core<?, ?> runner, Engine engine, File currentDir, String lang,
                                          Map<String, String> extraLangOptions) throws IOException {
        Builder build = Context.newBuilder()
                .engine(engine)
                .allowAllAccess(true)
                .allowNativeAccess(true)
                .allowExperimentalOptions(true)
                .allowHostClassLookup(name -> true)
                .hostClassLoader(REDIRECTING_CLASS_LOADER);

        for (Map.Entry<String, String> e : extraLangOptions.entrySet()) {
            try {
                build.option(e.getKey(), e.getValue());
            } catch (IllegalArgumentException ex) {
                runner.profile.logError(new RuntimeException("Invalid GraalVM option: " + e.getKey() + " = " + e.getValue(), ex));
            }
        }

        if (currentDir == null) {
            currentDir = runner.config.macroFolder;
        }
        build.currentWorkingDirectory(currentDir.toPath().toAbsolutePath());

        if (lang.equals("js")) {
            build.option("js.commonjs-require", "true");
            build.option("js.commonjs-require-cwd", currentDir.getCanonicalPath());
        }

        return build;
    }

    protected Context buildContext(File currentDir, String lang, Map<String, String> extraLangOptions, Map<String, Object> globals, Map<String, BaseLibrary> libs) throws IOException {
        final Context con = contextBuilder(runner, engine, currentDir, lang, extraLangOptions).build();

        try {
            final Value binds = con.getBindings(lang);
            if (globals != null) {
                globals.forEach(binds::putMember);
            }
            libs.forEach(binds::putMember);
            // Add libraries first so a type group with the same name is rejected instead of hiding one.
            GraalScriptTypes.install(con, lang, runner.scriptTypeRegistry.snapshot());
            if (lang.equals("js")) {
                GraalScriptJson.install(con);
            }
            return con;
        } catch (RuntimeException | Error failure) {
            // If setup fails, the caller never receives this context and cannot clean it up.
            con.close();
            throw failure;
        }
    }

    @Override
    protected void exec(EventContainer<GraalScriptContext> ctx, ScriptTrigger macro, BaseEvent event) throws Exception {
        Map<String, Object> globals = new HashMap<>();

        globals.put("event", event);
        globals.put("file", ctx.getCtx().getFile());
        globals.put("context", ctx);

        final GraalConfig conf = runner.config.getOptions(GraalConfig.class);
        if (conf.extraEngineOptions == null) {
            conf.extraEngineOptions = new LinkedHashMap<>();
        }

        if (conf.extraLangOptions == null) {
            conf.extraLangOptions = new LinkedHashMap<>();
        }

        Map<String, BaseLibrary> lib = retrieveLibs(ctx.getCtx());
        String lang = Source.findLanguage(ctx.getCtx().getFile());
        if (!engine.getLanguages().containsKey(lang)) {
            if (engine.getLanguages().containsKey("js")) {
                lang = "js";
            } else {
                lang = engine.getLanguages().keySet().stream().findFirst().orElseThrow(() -> new RuntimeException("No GraalVM languages installed!"));
            }
        }
        final Context con = buildContext(ctx.getCtx().getContainedFolder(), lang, conf.extraLangOptions.getOrDefault(lang, new LinkedHashMap<>()), globals, lib);
        ctx.getCtx().setContext(con);
        con.enter();
        try {
            assert ctx.getCtx().getFile() != null;
            con.eval(Source.newBuilder(lang, ctx.getCtx().getFile()).build());
        } finally {
            try {
                con.leave();
                ctx.getCtx().tasks.poll();
                WrappedThread next = ctx.getCtx().tasks.peek();
                if (next != null) {
                    next.notifyReady();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void exec(EventContainer<GraalScriptContext> ctx, String lang, String script, BaseEvent event) throws Exception {
        Map<String, Object> globals = new HashMap<>();

        globals.put("event", event);
        globals.put("file", ctx.getCtx().getFile());
        globals.put("context", ctx);

        final GraalConfig conf = runner.config.getOptions(GraalConfig.class);
        if (conf.extraEngineOptions == null) {
            conf.extraEngineOptions = new LinkedHashMap<>();
        }

        if (conf.extraLangOptions == null) {
            conf.extraLangOptions = new LinkedHashMap<>();
        }

        Map<String, BaseLibrary> lib = retrieveLibs(ctx.getCtx());
        lang = Source.findLanguage(new File(lang.startsWith(".") ? lang : "." + lang));
        if (!engine.getLanguages().containsKey(lang)) {
            if (engine.getLanguages().containsKey("js")) {
                lang = "js";
            } else {
                lang = engine.getLanguages().keySet().stream().findFirst().orElseThrow(() -> new RuntimeException("No GraalVM languages installed!"));
            }
        }
        final Context con = buildContext(ctx.getCtx().getContainedFolder(), lang, conf.extraLangOptions.getOrDefault(lang, new LinkedHashMap<>()), globals, lib);
        ctx.getCtx().setContext(con);
        con.enter();
        try {
            if (ctx.getCtx().getFile() != null) {
                con.eval(Source.newBuilder(lang, ctx.getCtx().getFile()).content(script).build());
            } else {
                con.eval(lang, script);
            }
        } catch (Throwable e) {
            throw e;
        } finally {
            try {
                con.leave();
                ctx.getCtx().tasks.poll();
                WrappedThread next = ctx.getCtx().tasks.peek();
                if (next != null) {
                    next.notifyReady();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public GraalScriptContext createContext(BaseEvent event, File file) {
        return new GraalScriptContext(runner, event, file);
    }

}
