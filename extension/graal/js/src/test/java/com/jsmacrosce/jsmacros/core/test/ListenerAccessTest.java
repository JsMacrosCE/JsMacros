package com.jsmacrosce.jsmacros.core.test;

import com.jsmacrosce.jsmacros.core.Core;
import com.jsmacrosce.jsmacros.core.MethodWrapper;
import com.jsmacrosce.jsmacros.core.config.ScriptTrigger;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.event.EventListener;
import com.jsmacrosce.jsmacros.core.event.IEventListener;
import com.jsmacrosce.jsmacros.core.event.impl.EventCustom;
import com.jsmacrosce.jsmacros.core.language.BaseScriptContext;
import com.jsmacrosce.jsmacros.core.language.EventContainer;
import com.jsmacrosce.jsmacros.core.library.impl.FJsMacros;
import com.jsmacrosce.jsmacros.test.BaseTest;
import com.jsmacrosce.jsmacros.test.stubs.CoreInstanceCreator;
import com.jsmacrosce.jsmacros.test.stubs.EventRegistryStub;
import com.jsmacrosce.jsmacros.test.stubs.ProfileStub;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Covers the two ways to reach listeners from a script: the script-created listeners returned by
 * {@code JsMacros.listeners(...)}, and the profile macros reported by {@code JsMacros.macroTriggers()}.
 * Macros are identified by their trigger because a script does not need the listener wrapper.
 */
class ListenerAccessTest extends BaseTest {

    private static final String EVENT = "ListenerAccessTestTick";

    @TempDir
    Path tempDir;

    @BeforeAll
    static void warmUpLanguageRuntime() throws InterruptedException {
        warmUpLanguage("js");
    }

    private static Core<ProfileStub, EventRegistryStub> core() {
        return CoreInstanceCreator.core;
    }

    @Override
    public String getLang() {
        return "js";
    }

    @BeforeEach
    void clearRegistryBeforeTest() {
        clearRegistry();
    }

    @AfterEach
    void clearRegistryAfterTest() {
        clearRegistry();
    }

    private static void clearRegistry() {
        // Tests share one core; start and end with no listeners so a macro count is predictable.
        for (Set<IEventListener> listeners : new ArrayList<>(core().eventRegistry.getListeners().values())) {
            listeners.clear();
        }
    }

    @Test
    void wrappedScriptsWaitForResultsWithoutGrantingEventWrites() throws Exception {
        var caller = new BaseScriptContext<Object>(core(), null, null) {
            @Override public boolean isMultiThreaded() { return false; }
        };
        var api = new FJsMacros(caller);
        var profile = core().profile;
        profile.joinedThreadStack.add(Thread.currentThread());
        try {
            var result = api.wrapScriptRunAsync("js", """
                    const waiting = JsMacros.getProfile().checkJoinedThreadStack();
                    if (waiting && !event.canModify()) event.setReturnInt(event.arg1 + event.arg2);
                    """);
            assertEquals(7, result.apply(3, 4));

            var waited = new AtomicBoolean();
            api.wrapScriptRun("js", """
                    event.arg1.set(JsMacros.getProfile().checkJoinedThreadStack() && !event.canModify());
                    """).accept(waited);
            assertTrue(waited.get());

            var finished = new CountDownLatch(1);
            api.wrapScriptRunAsync("js", """
                    event.arg1.set(JsMacros.getProfile().checkJoinedThreadStack());
                    event.arg2.countDown();
                    """).accept(waited, finished);
            assertTrue(finished.await(10, TimeUnit.SECONDS));
            assertFalse(waited.get());
        } finally {
            profile.joinedThreadStack.remove(Thread.currentThread());
            caller.closeContext();
        }
    }

    @Test
    void asyncListenerUsesOneWorkerWithItsPriorityAndScope() throws Exception {
        core().eventRegistry.addEvent(EVENT);
        EventCustom result = new EventCustom(core(), "result");
        var run = core().exec("js", """
                const listener = JsMacros.on("ListenerAccessTestTick", JavaWrapper.methodToJavaAsync(8, (e, h) => {
                    listener.off();
                    Time.sleep(1);
                    event.putString("state", [
                        JavaWrapper.getCurrentPriority(),
                        h.getLockThread() === Java.type("java.lang.Thread").currentThread(),
                        h.isLocked(), e.canModify()
                    ].join(","));
                    try { e.cancel(); } catch (error) { event.putString("blocked", "yes"); }
                }));
                """, null, result, null, null);
        try {
            run.getLockThread().join(10000);
            var listener = core().eventRegistry.getListeners(EVENT).iterator().next();
            EventCustom occurrence = new EventCustom(core(), EVENT);
            occurrence.cancelable = true;
            var handle = listener.trigger(occurrence);
            handle.getLockThread().join(10000);
            assertEquals("8,true,true,false", result.getString("state"));
            assertEquals("yes", result.getString("blocked"));
            assertFalse(handle.isLocked());
            assertFalse(occurrence.isCanceled());
            assertTrue(core().eventRegistry.getListeners(EVENT).isEmpty());
            assertTrue(run.getCtx().eventListeners.isEmpty());
            assertTrue(run.getCtx().getBoundEvents().isEmpty());
        } finally {
            run.getCtx().closeContext();
        }
    }

    @Test
    void nestedWaitReleasesTheFirstResultAfterItsHook() throws Exception {
        core().eventRegistry.addEvent(EVENT);
        EventCustom result = new EventCustom(core(), "result");
        var run = core().exec("js", """
                const next = JsMacros.createCustomEvent("ListenerAccessTestTick");
                const fire = JavaWrapper.methodToJava(() => next.trigger());
                const first = JsMacros.waitForEvent("ListenerAccessTestTick", null, fire);
                const second = JsMacros.waitForEvent("ListenerAccessTestTick", null, JavaWrapper.methodToJava(() => {
                    event.putString("during", String(first.context.isLocked()));
                    fire.run();
                }));
                event.putString("after", [first.context.isLocked(), second.context.isLocked(), next.canModify()].join(","));
                second.context.releaseLock();
                event.putString("creator", String(next.canModify()));
                """, null, result, null, null);
        try {
            run.getLockThread().join(10000);
            assertEquals("true", result.getString("during"));
            assertEquals("false,true,false", result.getString("after"));
            assertEquals("true", result.getString("creator"));
            assertTrue(run.getCtx().getBoundEvents().isEmpty());
        } finally {
            run.getCtx().closeContext();
        }
    }

    @Test
    void sameContextJoinFailsAndUnregisters() throws Exception {
        core().eventRegistry.addEvent(EVENT);
        EventCustom result = new EventCustom(core(), "result");
        var run = core().exec("js", """
                const next = JsMacros.createCustomEvent("ListenerAccessTestTick");
                next.joinable = true;
                try {
                    JsMacros.waitForEvent("ListenerAccessTestTick", true, null, JavaWrapper.methodToJava(() => next.trigger()));
                } catch (error) {
                    event.putObject("error", error);
                }
                """, null, result, null, null);
        try {
            run.getLockThread().join(10000);
            assertInstanceOf(IllegalThreadStateException.class, result.getObject("error"));
            assertTrue(run.getCtx().eventListeners.isEmpty());
            assertTrue(core().eventRegistry.getListeners(EVENT).isEmpty());
        } finally {
            run.getCtx().closeContext();
        }
    }

    @Test
    void waitFilterCannotEditItsOwnCustomEvent() throws InterruptedException {
        core().eventRegistry.addEvent(EVENT);
        EventCustom result = new EventCustom(core(), "test");
        EventContainer<?> run = core().exec("js", """
                const trigger = JsMacros.createCustomEvent("ListenerAccessTestTick");
                const match = JsMacros.waitForEvent("ListenerAccessTestTick",
                    JavaWrapper.methodToJava(evt => {
                        event.putString("filter", String(evt.canModify()));
                        try { evt.putString("changed", "yes"); }
                        catch (e) { event.putString("blocked", "yes"); }
                        return true;
                    }),
                    JavaWrapper.methodToJava(() => trigger.trigger()));
                event.putString("match", String(match.event.canModify()));
                match.context.releaseLock();
                event.putString("creator", String(trigger.canModify()));
                """, null, result, null, null);
        try {
            run.getCtx().getMainThread().join(10000);
            assertEquals("false", result.getString("filter"));
            assertEquals("yes", result.getString("blocked"));
            assertEquals("false", result.getString("match"));
            assertEquals("true", result.getString("creator"));
        } finally {
            run.getCtx().closeContext();
        }
    }

    @Test
    void joinedWatchdogCoversTheFilter() throws InterruptedException {
        var core = core();
        core.eventRegistry.addEvent(EVENT);
        EventCustom event = new EventCustom(core, "test");
        CountDownLatch ready = new CountDownLatch(1);
        CountDownLatch filtering = new CountDownLatch(1);
        CountDownLatch resume = new CountDownLatch(1);
        event.putObject("ready", ready);
        event.putObject("filtering", filtering);
        event.putObject("resume", resume);
        EventContainer<?> run = core.exec("js", """
                JsMacros.waitForEvent("ListenerAccessTestTick", true, JavaWrapper.methodToJava(evt => {
                    event.putString("joined", String(JsMacros.getProfile().checkJoinedThreadStack()));
                    event.putString("writable", String(evt.canModify()));
                    event.getObject("filtering").countDown();
                    event.getObject("resume").await();
                    return true;
                }), JavaWrapper.methodToJava(() => event.getObject("ready").countDown()));
                """, null, event, null, null);
        EventCustom trigger = new EventCustom(core, EVENT);
        trigger.joinable = true;
        Thread dispatch = Thread.ofPlatform().daemon().unstarted(trigger::trigger);
        core.profile.joinedThreadStack.add(dispatch);
        try {
            assertTrue(ready.await(10, TimeUnit.SECONDS));
            dispatch.start();
            assertTrue(filtering.await(5, TimeUnit.SECONDS));
            assertEquals("true", event.getString("joined"));
            assertEquals("false", event.getString("writable"));
            dispatch.join(5000);
            assertFalse(dispatch.isAlive(), "watchdog did not release the dispatcher");
            run.getCtx().getMainThread().join(5000);
            assertFalse(run.getCtx().getMainThread().isAlive());
            assertTrue(run.getCtx().isContextClosed());
            assertFalse(core.profile.joinedThreadStack.contains(run.getCtx().getMainThread()));
            assertTrue(core.eventRegistry.getListeners(EVENT).isEmpty());
        } finally {
            resume.countDown();
            core.profile.joinedThreadStack.remove(dispatch);
            run.getCtx().closeContext();
        }
    }

    @Test
    void queuedJoinedEventsCannotReplaceOrReleaseTheActiveLock() throws InterruptedException {
        core().eventRegistry.addEvent(EVENT);
        EventCustom event = new EventCustom(core(), "test");
        CountDownLatch ready = new CountDownLatch(1);
        CountDownLatch filtering = new CountDownLatch(1);
        CountDownLatch resume = new CountDownLatch(1);
        CountDownLatch accepted = new CountDownLatch(1);
        CountDownLatch finish = new CountDownLatch(1);
        event.putObject("ready", ready);
        event.putObject("filtering", filtering);
        event.putObject("resume", resume);
        event.putObject("accepted", accepted);
        event.putObject("finish", finish);
        EventContainer<?> run = core().exec("js", """
                const match = JsMacros.waitForEvent("ListenerAccessTestTick", true, JavaWrapper.methodToJava(evt => {
                    event.getObject("filtering").countDown();
                    event.getObject("resume").await();
                    return evt.getString("key") === "winner";
                }), JavaWrapper.methodToJava(() => event.getObject("ready").countDown()));
                match.event.cancel();
                event.getObject("accepted").countDown();
                event.getObject("finish").await();
                """, null, event, null, null);
        Thread waiter = run.getCtx().getMainThread();
        try {
            assertTrue(ready.await(10, TimeUnit.SECONDS));
            IEventListener listener = core().eventRegistry.getListeners(EVENT).iterator().next();
            EventCustom first = new EventCustom(core(), EVENT);
            first.joinable = true;
            EventContainer<?> rejected = listener.trigger(first);
            assertTrue(filtering.await(5, TimeUnit.SECONDS));
            EventCustom winner = new EventCustom(core(), EVENT);
            winner.cancelable = true;
            winner.putString("key", "winner");
            EventContainer<?> match = listener.trigger(winner);
            EventContainer<?> unused = listener.trigger(first);
            assertSame(rejected, run.getCtx().getBoundEvents().get(waiter));
            resume.countDown();
            assertTrue(accepted.await(5, TimeUnit.SECONDS));
            assertFalse(rejected.isLocked());
            assertFalse(unused.isLocked());
            assertTrue(winner.isCanceled());
            assertTrue(match.isLocked());
            assertSame(match, run.getCtx().getBoundEvents().get(waiter));
            finish.countDown();
            waiter.join(5000);
            assertFalse(match.isLocked(), "returning from the script should release the match");
        } finally {
            resume.countDown();
            finish.countDown();
            run.getCtx().closeContext();
        }
    }

    @Test
    void readOnlyDispatchReturnsWhileTheScriptIsBusy() throws InterruptedException {
        core().eventRegistry.addEvent(EVENT);
        EventCustom event = new EventCustom(core(), "test");
        CountDownLatch busy = new CountDownLatch(1);
        CountDownLatch resume = new CountDownLatch(1);
        event.putObject("busy", busy);
        event.putObject("resume", resume);
        EventContainer<?> run = core().exec("js", """
                const match = JsMacros.waitForEvent("ListenerAccessTestTick", null, JavaWrapper.methodToJava(() => {
                    event.getObject("busy").countDown();
                    event.getObject("resume").await();
                }));
                event.putString("matched", match.event.eventName);
                event.putString("writable", String(match.event.canModify()));
                match.context.releaseLock();
                """, null, event, null, null);
        try {
            assertTrue(busy.await(10, TimeUnit.SECONDS));
            EventCustom trigger = new EventCustom(core(), EVENT);
            trigger.cancelable = true;
            Thread dispatch = Thread.ofPlatform().daemon().start(trigger::trigger);
            dispatch.join(5000);
            assertFalse(dispatch.isAlive(), "read-only dispatch waited for the script");
            resume.countDown();
            run.getCtx().getMainThread().join(10000);
            assertEquals(EVENT, event.getString("matched"));
            assertEquals("false", event.getString("writable"));
        } finally {
            resume.countDown();
            run.getCtx().closeContext();
        }
    }

    @Test
    void interruptedJoinedDispatchCannotWinTheWait() throws InterruptedException {
        core().eventRegistry.addEvent(EVENT);
        EventCustom event = new EventCustom(core(), "test");
        CountDownLatch ready = new CountDownLatch(1);
        CountDownLatch filtering = new CountDownLatch(1);
        CountDownLatch resume = new CountDownLatch(1);
        event.putObject("ready", ready);
        event.putObject("filtering", filtering);
        event.putObject("resume", resume);
        EventContainer<?> run = core().exec("js", """
                const match = JsMacros.waitForEvent("ListenerAccessTestTick", true, JavaWrapper.methodToJava(evt => {
                    event.getObject("filtering").countDown();
                    event.getObject("resume").await();
                    return true;
                }), JavaWrapper.methodToJava(() => event.getObject("ready").countDown()));
                match.event.cancel();
                match.context.releaseLock();
                """, null, event, null, null);
        try {
            assertTrue(ready.await(10, TimeUnit.SECONDS));
            EventCustom first = new EventCustom(core(), EVENT);
            first.cancelable = true;
            Thread dispatch = Thread.ofPlatform().daemon().start(first::trigger);
            assertTrue(filtering.await(10, TimeUnit.SECONDS));
            dispatch.interrupt();
            dispatch.join(5000);
            assertFalse(dispatch.isAlive());
            resume.countDown();
            EventCustom second = new EventCustom(core(), EVENT);
            second.cancelable = true;
            Thread next = Thread.ofPlatform().daemon().start(second::trigger);
            next.join(5000);
            assertFalse(next.isAlive());
            run.getCtx().getMainThread().join(10000);
            assertFalse(first.isCanceled(), "the interrupted event was still writable");
            assertTrue(second.isCanceled(), "the next joined event should be delivered");
        } finally {
            resume.countDown();
            run.getCtx().closeContext();
        }
    }

    @Test
    void interruptingDispatchReleasesAnAcceptedEvent() throws InterruptedException {
        core().eventRegistry.addEvent(EVENT);
        EventCustom event = new EventCustom(core(), "test");
        CountDownLatch ready = new CountDownLatch(1);
        CountDownLatch accepted = new CountDownLatch(1);
        CountDownLatch resume = new CountDownLatch(1);
        event.putObject("ready", ready);
        event.putObject("accepted", accepted);
        event.putObject("resume", resume);
        EventContainer<?> run = core().exec("js", """
                const match = JsMacros.waitForEvent("ListenerAccessTestTick", true, null,
                    JavaWrapper.methodToJava(() => event.getObject("ready").countDown()));
                event.putString("before", String(match.event.canModify()));
                event.getObject("accepted").countDown();
                event.getObject("resume").await();
                event.putString("after", String(match.event.canModify()));
                match.context.releaseLock();
                """, null, event, null, null);
        try {
            assertTrue(ready.await(10, TimeUnit.SECONDS));
            EventCustom trigger = new EventCustom(core(), EVENT);
            trigger.cancelable = true;
            Thread dispatch = Thread.ofPlatform().daemon().start(trigger::trigger);
            assertTrue(accepted.await(10, TimeUnit.SECONDS));
            dispatch.interrupt();
            dispatch.join(5000);
            assertFalse(dispatch.isAlive());
            resume.countDown();
            run.getCtx().getMainThread().join(10000);
            assertEquals("true", event.getString("before"));
            assertEquals("false", event.getString("after"));
        } finally {
            resume.countDown();
            run.getCtx().closeContext();
        }
    }

    @Test
    void readOnlyDispatchFromAnotherTaskInTheSameScript() throws InterruptedException {
        core().eventRegistry.addEvent(EVENT);
        EventCustom event = new EventCustom(core(), "test");
        event.putObject("trigger", new EventCustom(core(), EVENT));
        EventContainer<?> run = core().exec("js", """
                const trigger = event.getObject("trigger");
                const match = JsMacros.waitForEvent("ListenerAccessTestTick",
                    JavaWrapper.methodToJava(() => {
                        JavaWrapper.deferCurrentTask();
                        return true;
                    }),
                    JavaWrapper.methodToJava(() => {
                        JavaWrapper.methodToJavaAsync(() => {
                            trigger.trigger();
                            event.putString("dispatched", "yes");
                        }).run();
                    }));
                match.context.releaseLock();
                while (!event.getString("dispatched")) JavaWrapper.deferCurrentTask();
                event.putString("matched", match.event.eventName);
                """, null, event, null, null);
        try {
            run.getCtx().getMainThread().join(10000);
            assertFalse(run.getCtx().getMainThread().isAlive());
            assertEquals(EVENT, event.getString("matched"));
            assertTrue(core().eventRegistry.getListeners(EVENT).isEmpty());
        } finally {
            run.getCtx().closeContext();
        }
    }

    @Test
    void eventsDuringBeforeWaitingAreFilteredInOrder() throws InterruptedException {
        core().eventRegistry.addEvent(EVENT);
        EventCustom event = new EventCustom(core(), "test");
        for (String key : new String[]{"first", "second"}) {
            EventCustom trigger = new EventCustom(core(), EVENT);
            trigger.putString("key", key);
            event.putObject(key, trigger);
        }
        EventContainer<?> run = core().exec("js", """
                const seen = [];
                const match = JsMacros.waitForEvent("ListenerAccessTestTick",
                    JavaWrapper.methodToJava(evt => {
                        seen.push(evt.getString("key"));
                        return seen.length === 2;
                    }),
                    JavaWrapper.methodToJava(() => {
                        event.getObject("first").trigger();
                        event.getObject("second").trigger();
                    }));
                event.putString("result", seen.join(",") + "/" + match.event.getString("key"));
                match.context.releaseLock();
                """, null, event, null, null);
        try {
            run.getCtx().getMainThread().join(10000);
            assertFalse(run.getCtx().getMainThread().isAlive());
            assertEquals("first,second/second", event.getString("result"));
        } finally {
            run.getCtx().closeContext();
        }
    }

    @Test
    void macroTriggersExposeGuiMacrosButNotScriptListeners() throws InterruptedException {
        core().eventRegistry.addEvent(EVENT);
        ScriptTrigger macro = new ScriptTrigger(ScriptTrigger.TriggerType.EVENT, EVENT,
                Path.of("macro.js"), true, false);
        core().eventRegistry.addListener(EVENT, new EventListener(macro, core()));

        EventCustom result = runTestScript("""
                const macros = JsMacros.macroTriggers();
                event.putString("count", String(macros.size()));
                event.putString("event", macros.get(0).getEvent());
                event.putString("enabled", String(macros.get(0).getEnabled()));
                event.putString("scriptListeners", String(JsMacros.listeners("ListenerAccessTestTick").size()));
                """);

        assertEquals("1", result.getString("count"));
        assertEquals(EVENT, result.getString("event"));
        assertEquals("true", result.getString("enabled"));
        assertEquals("0", result.getString("scriptListeners"),
                "macroTriggers must not make profile macros look like script listeners");
    }

    @Test
    void scriptCanDisableAMacroWithoutUnregisteringIt() throws Exception {
        core().eventRegistry.addEvent(EVENT);
        Path file = tempDir.resolve("macro.js");
        Files.writeString(file, "0");
        ScriptTrigger trigger = new ScriptTrigger(ScriptTrigger.TriggerType.EVENT, EVENT, file, true, false);
        EventListener listener = new EventListener(trigger, core());
        core().eventRegistry.addListener(EVENT, listener);

        EventContainer<?> enabledRun = listener.trigger(new EventCustom(core(), EVENT));
        assertNotNull(enabledRun, "an enabled macro starts");
        enabledRun.awaitLock(() -> {});

        EventCustom result = runTestScript("""
                const macros = JsMacros.macroTriggers();
                macros.get(0).setEnabled(false);
                event.putString("enabled", String(macros.get(0).getEnabled()));
                """);

        assertEquals("false", result.getString("enabled"));
        assertFalse(trigger.getEnabled());
        assertEquals(1, core().eventRegistry.getListeners(EVENT).size(),
                "disabling a macro keeps its listener registered");
        assertNull(listener.trigger(new EventCustom(core(), EVENT)),
                "a disabled macro does not start a script");
    }

    @Test
    void disableScriptListenersLeavesMacrosAlone() throws InterruptedException {
        core().eventRegistry.addEvent(EVENT);
        ScriptTrigger macro = new ScriptTrigger(ScriptTrigger.TriggerType.EVENT, EVENT,
                Path.of("macro.js"), true, false);
        core().eventRegistry.addListener(EVENT, new EventListener(macro, core()));

        runTestScript("JsMacros.disableScriptListeners()");

        assertTrue(macro.getEnabled(), "script listener cleanup must not disable profile macros");
        assertEquals(1, core().eventRegistry.getListeners(EVENT).size());
    }

    @Test
    void listenerSnapshotIsDetached() {
        core().eventRegistry.addEvent(EVENT);
        core().eventRegistry.addListener(EVENT, event -> null);
        Map<String, Set<IEventListener>> snapshot = core().eventRegistry.getListenersSnapshot();
        assertEquals(1, snapshot.get(EVENT).size());

        core().eventRegistry.addListener(EVENT, event -> null);
        assertEquals(1, snapshot.get(EVENT).size(), "the snapshot did not follow later additions");
        assertEquals(2, core().eventRegistry.getListeners(EVENT).size());
    }

    /**
     * The no-argument cleanup walks every event name. It used to walk the live map, which can grow
     * while dispatch touches a name it has not seen before.
     */
    @Test
    void noArgCleanupSurvivesConcurrentRegistration() throws Exception {
        core().eventRegistry.addEvent(EVENT);
        AtomicBoolean stop = new AtomicBoolean();
        Thread dispatcher = new Thread(() -> {
            int i = 0;
            while (!stop.get()) {
                core().eventRegistry.getListeners("ListenerAccessTestUnseen-" + (i++ % 500));
            }
        }, "listener-access-test-dispatch");
        dispatcher.start();
        try {
            for (int round = 0; round < 25; round++) {
                for (int i = 0; i < 4; i++) {
                    core().eventRegistry.addListener(EVENT, new ScriptStub(EVENT));
                }
                runTestScript("JsMacros.disableScriptListeners()");
                assertEquals(0, core().eventRegistry.getListeners(EVENT).size(),
                        "round " + round + " left script listeners registered");
            }
        } finally {
            stop.set(true);
            dispatcher.join(5000);
        }
    }

    /** Stands in for the listener {@code JsMacros.on} registers, which removes itself on {@code off()}. */
    private static final class ScriptStub implements FJsMacros.ScriptEventListener {
        private final String event;

        ScriptStub(String event) {
            this.event = event;
        }

        @Override
        public EventContainer<?> trigger(BaseEvent event) {
            return null;
        }

        @Override
        public String getCreatorName() {
            return "listener-access-test";
        }

        @Override
        public MethodWrapper<BaseEvent, EventContainer<?>, Object, ?> getWrapper() {
            return null;
        }

        @Override
        public BaseScriptContext<?> getCtx() {
            return null;
        }

        @Override
        public void off() {
            core().eventRegistry.removeListener(event, this);
        }
    }
}
