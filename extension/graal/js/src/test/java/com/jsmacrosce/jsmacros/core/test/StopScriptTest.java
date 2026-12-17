package com.jsmacrosce.jsmacros.core.test;

import com.jsmacrosce.jsmacros.core.Core;
import com.jsmacrosce.jsmacros.core.classes.Registrable;
import com.jsmacrosce.jsmacros.core.config.ScriptTrigger;
import com.jsmacrosce.jsmacros.core.event.IEventListener;
import com.jsmacrosce.jsmacros.core.event.impl.EventCustom;
import com.jsmacrosce.jsmacros.core.language.BaseScriptContext.ScriptContextClosedException;
import com.jsmacrosce.jsmacros.core.language.EventContainer;
import com.jsmacrosce.jsmacros.graal.language.impl.GraalScriptContext;
import com.jsmacrosce.jsmacros.core.library.impl.FJsMacros;
import com.jsmacrosce.jsmacros.core.service.EventService;
import com.jsmacrosce.jsmacros.core.service.ServiceTrigger;
import com.jsmacrosce.jsmacros.test.BaseTest;
import org.junit.jupiter.api.BeforeAll;
import com.jsmacrosce.jsmacros.test.stubs.CoreInstanceCreator;
import com.jsmacrosce.jsmacros.test.stubs.EventRegistryStub;
import com.jsmacrosce.jsmacros.test.stubs.ProfileStub;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class StopScriptTest extends BaseTest {

    @BeforeAll
    static void warmUpLanguageRuntime() throws InterruptedException {
        warmUpLanguage("js");
    }

    private final Core<ProfileStub, EventRegistryStub> core = CoreInstanceCreator.createCore();

    private static final class TestRegistrable implements Registrable<Object> {
        private final AtomicInteger removals = new AtomicInteger();

        @Override
        public Object register() {
            return this;
        }

        @Override
        public Object unregister() {
            removals.incrementAndGet();
            return this;
        }
    }

    @Override
    public String getLang() {
        return "js";
    }

    private void awaitThread(Thread thread) throws InterruptedException {
        assertNotNull(thread);
        thread.join(10000);
        assertFalse(thread.isAlive(), () -> "script did not finish: " + thread + " "
                + java.util.Arrays.toString(thread.getStackTrace()) + " " + core.getContexts().stream()
                .map(ctx -> "owners=" + ctx.getBoundThreads() + ", deliveries=" + ctx.getBoundEvents()
                        + ", active=" + (ctx instanceof GraalScriptContext graal
                        ? Optional.ofNullable(graal.tasks.peek()).map(entry -> entry.thread).orElse(null) : null)).toList());
    }

    private void stopExternally(EventContainer<?> run) throws Exception {
        // stopScript aborts its caller even when invoked from a test thread.
        FutureTask<?> stop = new FutureTask<>(() -> assertThrows(ScriptContextClosedException.class,
                () -> new FJsMacros(run.getCtx()).stopScript()));
        Thread.ofPlatform().daemon().start(stop);
        stop.get(10, TimeUnit.SECONDS);
    }

    private void awaitSleep(Thread thread) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (thread.getState() != Thread.State.TIMED_WAITING && System.nanoTime() < deadline) Thread.sleep(5);
        assertEquals(Thread.State.TIMED_WAITING, thread.getState());
    }

    @Test
    void externalScriptStopRespectsServiceOwnership(@TempDir Path temp) throws Exception {
        String trigger = "SharedServiceListener";
        core.eventRegistry.addEvent(trigger);
        var result = new EventCustom(core, "result");
        var parent = core.exec("js", """
                event.putObject("callback", JavaWrapper.methodToJava(() => event.putString("called", "yes")));
                """, null, result, null, null);
        awaitThread(parent.getLockThread());
        try {
            for (boolean all : new boolean[]{false, true}) {
                String name = "SharedService" + all;
                Path script = temp.resolve("service.js");
                Files.writeString(script, """
                        event.stopListener = JavaWrapper.methodToJava(() => {
                            JsMacros.stopScript();
                            event.putString("order", "stop");
                        });
                        event.postStopListener = JavaWrapper.methodToJava(() => {
                            event.putString("order", event.getString("order") + "/post");
                        });
                        event.putObject("context", context);
                        """);
                assertTrue(core.services.registerService(name, new ServiceTrigger(script, false)));
                core.services.startService(name);
                EventService service = core.services.getServiceData(name);
                try {
                    var ctx = core.getContexts().stream().filter(c -> c.getTriggeringEvent() == service).findFirst().orElseThrow();
                    awaitThread(ctx.getMainThread());
                    service.unregisterOnStop(all);
                    IEventListener listener = new FJsMacros(ctx).on(trigger,
                            (com.jsmacrosce.jsmacros.core.MethodWrapper) result.getObject("callback"));
                    stopExternally((EventContainer<?>) service.getObject("context"));
                    assertEquals("stop/post", service.getString("order"));
                    assertTrue(ctx.eventListeners.isEmpty());
                    assertEquals(!all, core.eventRegistry.getListeners(trigger).contains(listener));
                    if (!all) {
                        var callback = listener.trigger(new EventCustom(core, trigger));
                        awaitThread(callback.getLockThread());
                        assertEquals("yes", result.getString("called"));
                        listener.off();
                    }
                    assertTrue(parent.getCtx().eventListeners.isEmpty());
                } finally {
                    core.services.unregisterService(name);
                }
            }
        } finally {
            parent.getCtx().closeContext();
        }
    }

    @Test
    void stopsOnlyTheCurrentRunAndItsListeners() throws InterruptedException {
        String name = "StopScriptTestTopLevel";
        core.eventRegistry.addEvent(name);
        core.profile.errors.clear();

        EventCustom otherEvent = new EventCustom(core, "other");
        EventContainer<?> other = core.exec("js", """
                JsMacros.on('StopScriptTestTopLevel', JavaWrapper.methodToJava(() => {}));
                """, null, otherEvent, null, null);
        awaitThread(other.getCtx().getMainThread());

        EventCustom event = new EventCustom(core, "test");
        AtomicReference<Throwable> failure = new AtomicReference<>();
        EventContainer<?> run = core.exec("js", """
                JsMacros.on('StopScriptTestTopLevel', JavaWrapper.methodToJava(() => {}));
                JsMacros.once('StopScriptTestTopLevel', JavaWrapper.methodToJava(() => {}));
                event.putString('before', 'yes');
                JsMacros.stopScript();
                event.putString('after', 'unexpected');
                """, null, event, null, failure::set);
        awaitThread(run.getCtx().getMainThread());

        assertEquals("yes", event.getString("before"));
        assertNull(event.getString("after"));
        assertTrue(run.getCtx().isContextClosed());
        assertFalse(run.isLocked());
        assertNull(failure.get());
        assertTrue(core.profile.errors.isEmpty(), core.profile.errors.toString());
        assertEquals(1, core.eventRegistry.getListeners(name).size());
        assertFalse(other.getCtx().isContextClosed());

        core.eventRegistry.getListeners(name).forEach(IEventListener::off);
        other.getCtx().closeContext();
    }

    @Test
    void stopFromListenerRemovesItsOtherListenersWithoutLogging() throws InterruptedException {
        String trigger = "StopScriptTestCallback";
        String other = "StopScriptTestOtherCallback";
        core.eventRegistry.addEvent(trigger);
        core.eventRegistry.addEvent(other);
        core.profile.errors.clear();

        EventCustom event = new EventCustom(core, "test");
        EventContainer<?> run = core.exec("js", """
                JsMacros.on('StopScriptTestCallback', JavaWrapper.methodToJava(() => {
                  event.putString('before', 'yes');
                  JsMacros.stopScript();
                  event.putString('after', 'unexpected');
                }));
                JsMacros.once('StopScriptTestOtherCallback', JavaWrapper.methodToJava(() => {}));
                """, null, event, null, null);
        awaitThread(run.getCtx().getMainThread());

        IEventListener listener = core.eventRegistry.getListeners(trigger).iterator().next();
        EventCustom cancellable = new EventCustom(core, trigger);
        cancellable.cancelable = true;
        EventContainer<?> callback = listener.trigger(cancellable);
        awaitThread(callback.getLockThread());

        assertEquals("yes", event.getString("before"));
        assertNull(event.getString("after"));
        assertTrue(run.getCtx().isContextClosed());
        assertFalse(callback.isLocked());
        assertTrue(core.eventRegistry.getListeners(trigger).isEmpty());
        assertTrue(core.eventRegistry.getListeners(other).isEmpty());
        assertTrue(core.profile.errors.isEmpty(), core.profile.errors.toString());
    }

    @Test
    void stopInterruptsAnEventWaitAndRemovesItsListener() throws InterruptedException {
        String name = "StopScriptTestWaiting";
        core.eventRegistry.addEvent(name);
        core.profile.errors.clear();

        EventCustom event = new EventCustom(core, "test");
        AtomicReference<Throwable> failure = new AtomicReference<>();
        EventContainer<?> run = core.exec("js", """
                JavaWrapper.methodToJavaAsync(() => {
                  JsMacros.waitForEvent('StopScriptTestWaiting');
                  event.putString('afterWait', 'unexpected');
                }).run();
                while (JsMacros.listeners('StopScriptTestWaiting').isEmpty()) {
                  JavaWrapper.deferCurrentTask();
                }
                JsMacros.stopScript();
                """, null, event, null, failure::set);
        awaitThread(run.getCtx().getMainThread());
        for (Thread thread : run.getCtx().getBoundThreads()) awaitThread(thread);

        assertTrue(run.getCtx().isContextClosed());
        assertTrue(core.eventRegistry.getListeners(name).isEmpty());
        assertNull(event.getString("afterWait"));
        assertNull(failure.get());
        assertTrue(core.profile.errors.isEmpty(), core.profile.errors.toString());
    }

    private void awaitAdmissions(GraalScriptContext ctx, int expected) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        synchronized (ctx.tasks) {
            while (ctx.tasks.toArray().length < expected) {
                long remaining = deadline - System.nanoTime();
                assertTrue(remaining > 0, () -> "waiting for " + expected + " admissions, owners="
                        + ctx.getBoundThreads() + ", deliveries=" + ctx.getBoundEvents() + ", active=" + ctx.tasks.peek());
                TimeUnit.NANOSECONDS.timedWait(ctx.tasks, remaining);
            }
        }
    }

    @Test
    void selectionUsesPriorityThenQueueAdmissionOrder() throws Exception {
        var ready = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var event = new EventCustom(core, "order");
        var order = new ArrayList<String>();
        event.putObject("ready", ready);
        event.putObject("release", release);
        event.putObject("order", order);
        var run = core.exec("js", """
                for (const [name, priority] of [["first", 5], ["second", 5], ["high", 8]]) {
                    event.putObject(name, JavaWrapper.methodToJavaAsync(priority, () => {
                        event.getObject("order").add(name);
                        return name;
                    }));
                }
                event.getObject("ready").countDown();
                event.getObject("release").await();
                """, null, event, null, null);
        var ctx = (GraalScriptContext) run.getCtx();
        var calls = new ArrayList<FutureTask<?>>();
        try {
            assertTrue(ready.await(10, TimeUnit.SECONDS));
            for (String name : List.of("first", "second", "high")) {
                var callback = (java.util.function.Supplier<?>) event.getObject(name);
                var result = new FutureTask<>(callback::get);
                calls.add(result);
                Thread.ofPlatform().daemon().start(result);
                awaitAdmissions(ctx, calls.size() + 1);
            }
        } finally {
            release.countDown();
        }
        try {
            for (var call : calls) assertNotNull(call.get(10, TimeUnit.SECONDS));
            assertEquals(List.of("high", "first", "second"), order);
            assertTrue(ctx.tasks.isEmpty());
        } finally {
            ctx.closeContext();
        }
    }

    @Test
    void stopCancelsCallbacksAlreadyQueuedInTheSameRun() throws InterruptedException {
        String first = "StopScriptTestActiveCallback";
        String second = "StopScriptTestQueuedCallback";
        core.eventRegistry.addEvent(first);
        core.eventRegistry.addEvent(second);
        core.profile.errors.clear();
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch proceed = new CountDownLatch(1);
        EventCustom event = new EventCustom(core, "test");
        event.putObject("entered", entered);
        event.putObject("proceed", proceed);
        EventContainer<?> run = core.exec("js", """
                JsMacros.on('StopScriptTestActiveCallback', JavaWrapper.methodToJava(() => {
                  event.getObject('entered').countDown();
                  event.getObject('proceed').await();
                  JsMacros.stopScript();
                }));
                JsMacros.on('StopScriptTestQueuedCallback', JavaWrapper.methodToJava(() => {
                  event.putString('queued', 'unexpected');
                }));
                """, null, event, null, null);
        awaitThread(run.getCtx().getMainThread());
        EventContainer<?> active = core.eventRegistry.getListeners(first).iterator().next()
                .trigger(new EventCustom(core, first));
        assertTrue(entered.await(10, TimeUnit.SECONDS));
        EventContainer<?> queued = core.eventRegistry.getListeners(second).iterator().next()
                .trigger(new EventCustom(core, second));
        try {
            awaitAdmissions((GraalScriptContext) run.getCtx(), 2);
        } finally {
            proceed.countDown();
        }
        awaitThread(active.getLockThread());
        awaitThread(queued.getLockThread());
        assertNull(event.getString("queued"));
        assertTrue(core.eventRegistry.getListeners(first).isEmpty());
        assertTrue(core.eventRegistry.getListeners(second).isEmpty());
        assertTrue(core.profile.errors.isEmpty(), core.profile.errors.toString());
    }

    @Test
    void stopUnblocksAnEventAlreadyBeingDispatchedToAWaiter() throws Exception {
        String name = "StopScriptTestDispatchingWait";
        core.eventRegistry.addEvent(name);
        core.profile.errors.clear();
        CountDownLatch ready = new CountDownLatch(1);
        CountDownLatch proceed = new CountDownLatch(1);
        EventCustom event = new EventCustom(core, "test");
        event.putObject("ready", ready);
        event.putObject("proceed", proceed);
        EventContainer<?> run = core.exec("js", """
                JavaWrapper.methodToJavaAsync(() => JsMacros.waitForEvent('StopScriptTestDispatchingWait', true,
                  JavaWrapper.methodToJava(() => {
                    event.getObject('ready').countDown();
                    event.getObject('proceed').await();
                    return true;
                  }))).run();
                while (JsMacros.listeners('StopScriptTestDispatchingWait').isEmpty()) JavaWrapper.deferCurrentTask();
                """, null, event, null, null);
        awaitThread(run.getCtx().getMainThread());
        EventCustom trigger = new EventCustom(core, name);
        trigger.joinable = true;
        Thread dispatch = Thread.ofPlatform().daemon().start(trigger::trigger);
        assertTrue(ready.await(10, TimeUnit.SECONDS));
        try {
            assertTrue(dispatch.isAlive(), "joined dispatch should wait for the filter");
            stopExternally(run);
            awaitThread(dispatch);
        } finally {
            proceed.countDown();
        }
        assertTrue(core.eventRegistry.getListeners(name).isEmpty());
        assertTrue(core.profile.errors.isEmpty(), core.profile.errors.toString());
    }

    @Test
    void externalStopInterruptsRunningScriptWhileAnotherTaskSleeps() throws Exception {
        String name = "StopScriptTestExternalWhileSleeping";
        core.eventRegistry.addEvent(name);
        core.profile.errors.clear();
        EventContainer<?> run = core.exec("js", """
                JavaWrapper.methodToJavaAsync(() => JsMacros.waitForEvent('StopScriptTestExternalWhileSleeping')).run();
                while (JsMacros.listeners('StopScriptTestExternalWhileSleeping').isEmpty()) JavaWrapper.deferCurrentTask();
                while (true) {}
                """, null, new EventCustom(core, "test"), null, null);
        long deadline = System.nanoTime() + 10_000_000_000L;
        while (core.eventRegistry.getListeners(name).isEmpty() && System.nanoTime() < deadline) Thread.sleep(10);
        assertFalse(core.eventRegistry.getListeners(name).isEmpty());
        stopExternally(run);
        awaitThread(run.getCtx().getMainThread());
        assertTrue(run.getCtx().isContextClosed());
        assertTrue(core.eventRegistry.getListeners(name).isEmpty());
        assertTrue(core.profile.errors.isEmpty(), core.profile.errors.toString());
    }

    @RepeatedTest(5)
    void selfStopReleasesSleepingTasksBehindTheCaller() throws InterruptedException {
        core.profile.errors.clear();
        EventCustom event = new EventCustom(core, "test");
        EventContainer<?> run = core.exec("js", """
                for (let i = 0; i < 3; i++) {
                    JavaWrapper.methodToJavaAsync(() => {
                        event.putObject("worker" + i, Java.type("java.lang.Thread").currentThread());
                        Time.sleep(60000);
                        event.putString("after", "unexpected");
                    }).run();
                }
                while (!event.getObject("worker0") || !event.getObject("worker1") || !event.getObject("worker2")) {
                    JavaWrapper.deferCurrentTask();
                }
                JsMacros.stopScript();
                """, null, event, null, null);
        awaitThread(run.getCtx().getMainThread());
        for (int i = 0; i < 3; i++) awaitThread((Thread) event.getObject("worker" + i));
        assertNull(event.getString("after"));
        assertTrue(run.getCtx().isContextClosed());
        assertTrue(((GraalScriptContext) run.getCtx()).tasks.isEmpty());
        assertTrue(core.profile.errors.isEmpty(), core.profile.errors.toString());
    }

    @Test
    void anOrdinaryInterruptOnlyEndsOneSleep() throws InterruptedException {
        EventCustom event = new EventCustom(core, "test");
        CountDownLatch ready = new CountDownLatch(1);
        event.putObject("ready", ready);
        EventContainer<?> run = core.exec("js", """
                event.getObject("ready").countDown();
                try { Time.sleep(60000); } catch (e) { event.putObject("caught", e); }
                Time.sleep(1);
                event.putString("resumed", "yes");
                """, null, event, null, null);
        Thread main = run.getCtx().getMainThread();
        assertTrue(ready.await(10, TimeUnit.SECONDS));
        awaitSleep(main);
        main.interrupt();
        awaitThread(main);
        assertInstanceOf(InterruptedException.class, event.getObject("caught"));
        assertEquals("yes", event.getString("resumed"));
    }

    @Test
    void catchingAnInterruptedSleepCannotPreventExternalStop() throws Exception {
        core.profile.errors.clear();
        EventCustom event = new EventCustom(core, "test");
        CountDownLatch ready = new CountDownLatch(1);
        event.putObject("ready", ready);
        EventContainer<?> run = core.exec("js", """
                event.getObject("ready").countDown();
                try { Time.sleep(60000); } catch (e) { while (true) {} }
                event.putString("after", "unexpected");
                """, null, event, null, null);
        assertTrue(ready.await(10, TimeUnit.SECONDS));
        awaitSleep(run.getCtx().getMainThread());
        stopExternally(run);
        awaitThread(run.getCtx().getMainThread());
        assertNull(event.getString("after"));
        assertTrue(core.profile.errors.isEmpty(), core.profile.errors.toString());
    }

    @Test
    void stopBeforeWaitingDoesNotWaitForItsOwnCallback() throws InterruptedException {
        String name = "StopScriptTestBeforeWaiting";
        core.eventRegistry.addEvent(name);
        core.profile.errors.clear();
        EventCustom event = new EventCustom(core, "test");
        EventContainer<?> run = core.exec("js", """
                JsMacros.waitForEvent("StopScriptTestBeforeWaiting", null, JavaWrapper.methodToJava(() => {
                    event.putString("before", "yes");
                    JsMacros.stopScript();
                }));
                event.putString("after", "unexpected");
                """, null, event, null, null);
        awaitThread(run.getCtx().getMainThread());
        assertEquals("yes", event.getString("before"));
        assertNull(event.getString("after"));
        assertTrue(run.getCtx().isContextClosed());
        assertTrue(core.eventRegistry.getListeners(name).isEmpty());
        assertTrue(core.profile.errors.isEmpty(), core.profile.errors.toString());
    }

    @Test
    void sleepingCallbackReturnsBorrowedThreadWithoutInterruptStatus() throws Exception {
        EventCustom event = new EventCustom(core, "test");
        CountDownLatch ready = new CountDownLatch(1);
        event.putObject("ready", ready);
        EventContainer<?> run = core.exec("js", """
                event.putObject("callback", JavaWrapper.methodToJava(() => {
                    event.getObject("ready").countDown();
                    Time.sleep(60000);
                    event.putString("after", "unexpected");
                }));
                """, null, event, null, null);
        awaitThread(run.getCtx().getMainThread());
        Runnable callback = (Runnable) event.getObject("callback");
        FutureTask<Boolean> borrowed = new FutureTask<>(() -> {
            Throwable failure = assertThrows(Throwable.class, callback::run);
            assertTrue(run.getCtx().isScriptStopException(failure), failure::toString);
            return Thread.currentThread().isInterrupted();
        });
        Thread thread = Thread.ofPlatform().daemon().start(borrowed);
        assertTrue(ready.await(10, TimeUnit.SECONDS));
        awaitSleep(thread);
        stopExternally(run);
        assertFalse(borrowed.get(10, TimeUnit.SECONDS));
        assertNull(event.getString("after"));
        assertFalse(run.getCtx().getBoundThreads().contains(thread));
    }

    @Test
    void unexpectedScriptErrorsStillReachTheFailureHandler() throws InterruptedException {
        AtomicReference<Throwable> failure = new AtomicReference<>();
        EventContainer<?> run = core.exec("js", "throw new Error('real failure');", null,
                new EventCustom(core, "test"), null, failure::set);
        awaitThread(run.getCtx().getMainThread());
        assertNotNull(failure.get());
        assertTrue(failure.get().getMessage().contains("real failure"));
    }

    @Test
    void stoppingAChildScriptCallsItsCompletionCallbackWithoutAnError() throws InterruptedException {
        core.profile.errors.clear();
        CountDownLatch completed = new CountDownLatch(1);
        EventCustom event = new EventCustom(core, "test");
        event.putObject("completed", completed);
        EventContainer<?> parent = core.exec("js", """
                JsMacros.runScript('js', 'JsMacros.stopScript();', JavaWrapper.methodToJava((error) => {
                  event.putString('result', error == null ? 'success' : String(error));
                  event.getObject('completed').countDown();
                }));
                """, null, event, null, null);
        awaitThread(parent.getCtx().getMainThread());
        assertTrue(completed.await(10, TimeUnit.SECONDS));
        assertEquals("success", event.getString("result"));
        assertTrue(core.profile.errors.isEmpty(), core.profile.errors.toString());
        parent.getCtx().closeContext();
    }

    @Test
    void stoppingAFileScriptCallsItsCompletionCallback(@TempDir Path temp) throws Exception {
        Path script = temp.resolve("stop.js");
        Files.writeString(script, "JsMacros.stopScript();");
        CountDownLatch completed = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        EventContainer<?> run = core.exec(new ScriptTrigger(ScriptTrigger.TriggerType.EVENT,
                "StopScriptTest", script, true, false), new EventCustom(core, "test"),
                completed::countDown, failure::set);
        awaitThread(run.getCtx().getMainThread());
        assertTrue(completed.await(10, TimeUnit.SECONDS));
        assertNull(failure.get());
    }

    @Test
    void stopFromAnAsyncWrapperDoesNotLogCancellation() throws InterruptedException {
        core.profile.errors.clear();
        EventCustom event = new EventCustom(core, "test");
        EventContainer<?> run = core.exec("js", """
                JavaWrapper.methodToJavaAsync(() => {
                  event.putObject('worker', Java.type('java.lang.Thread').currentThread());
                  JsMacros.stopScript();
                  event.putString('after', 'unexpected');
                }).run();
                """, null, event, null, null);
        awaitThread(run.getCtx().getMainThread());
        long deadline = System.nanoTime() + 10_000_000_000L;
        while (event.getObject("worker") == null && System.nanoTime() < deadline) Thread.sleep(10);
        Thread worker = (Thread) event.getObject("worker");
        awaitThread(worker);
        assertTrue(run.getCtx().isContextClosed());
        assertNull(event.getString("after"));
        assertTrue(core.profile.errors.isEmpty(), core.profile.errors.toString());
    }

    @Test
    void stopServiceRunsItsStopCallbacks(@TempDir Path temp) throws Exception {
        String name = "StopScriptTestService";
        core.profile.errors.clear();
        Path script = temp.resolve("service.js");
        Files.writeString(script, """
                event.stopListener = JavaWrapper.methodToJava(() => event.putString('stop', 'yes'));
                event.postStopListener = JavaWrapper.methodToJava(() => event.putString('post', 'yes'));
                while (event.getObject('resource') === null) Time.sleep(10);
                event.unregisterOnStop(false, event.getObject('resource'));
                event.putString('ready', 'yes');
                while (event.getString('go') !== 'yes') Time.sleep(10);
                JsMacros.stopScript();
                event.putString('after', 'unexpected');
                """);
        assertTrue(core.services.registerService(name, new ServiceTrigger(script, false)));
        core.services.startService(name);
        EventService event = core.services.getServiceData(name);
        TestRegistrable resource = new TestRegistrable();
        event.putObject("resource", resource);
        long deadline = System.nanoTime() + 10_000_000_000L;
        while (event.getString("ready") == null && System.nanoTime() < deadline) Thread.sleep(10);
        assertEquals("yes", event.getString("ready"));
        EventContainer<?> run = core.getContexts().stream()
                .filter(ctx -> ctx.getTriggeringEvent() == event)
                .findFirst().map(EventContainer::new).orElse(null);
        assertNotNull(run);
        event.putString("go", "yes");
        awaitThread(run.getCtx().getMainThread());

        assertEquals("yes", event.getString("stop"));
        assertEquals("yes", event.getString("post"));
        assertEquals(1, resource.removals.get());
        assertNull(event.getString("after"));
        assertTrue(run.getCtx().isContextClosed());
        assertFalse(core.services.isCrashed(name));
        assertTrue(core.profile.errors.isEmpty(), core.profile.errors.toString());
        core.services.unregisterService(name);
    }

    @Test
    void serviceCanStopItselfWhileAnotherThreadStopsIt(@TempDir Path temp) throws Exception {
        String name = "StopScriptTestConcurrentService";
        String trigger = "StopScriptTestServiceTrigger";
        core.eventRegistry.addEvent(trigger);
        core.profile.errors.clear();
        Path script = temp.resolve("service.js");
        Files.writeString(script, """
                event.stopListener = JavaWrapper.methodToJava(() => event.putString('stop', 'yes'));
                event.putObject("queued", JavaWrapper.methodToJavaAsync(10, () => event.putString("late", "unexpected")));
                JsMacros.on('StopScriptTestServiceTrigger', JavaWrapper.methodToJava(() => {
                  event.getObject('entered').countDown();
                  event.getObject('proceed').await();
                  JsMacros.stopScript();
                  event.putString('after', 'unexpected');
                }));
                event.putString('ready', 'yes');
                """);
        assertTrue(core.services.registerService(name, new ServiceTrigger(script, false)));
        core.services.startService(name);
        EventService event = core.services.getServiceData(name);
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch proceed = new CountDownLatch(1);
        event.putObject("entered", entered);
        event.putObject("proceed", proceed);
        long deadline = System.nanoTime() + 10_000_000_000L;
        while (event.getString("ready") == null && System.nanoTime() < deadline) Thread.sleep(10);
        assertEquals("yes", event.getString("ready"));
        Thread main = core.getContexts().stream().filter(ctx -> ctx.getTriggeringEvent() == event)
                .findFirst().orElseThrow().getMainThread();
        awaitThread(main);
        IEventListener listener = core.eventRegistry.getListeners(trigger).iterator().next();
        EventContainer<?> callback = listener.trigger(new EventCustom(core, trigger));
        assertTrue(entered.await(10, TimeUnit.SECONDS));

        // A higher priority callback admitted before shutdown must not run ahead of the stop hook.
        ((Runnable) event.getObject("queued")).run();
        awaitAdmissions((GraalScriptContext) callback.getCtx(), 2);
        Thread externalStop = new Thread(() -> core.services.stopService(name));
        externalStop.setDaemon(true);
        externalStop.start();
        try {
            awaitAdmissions((GraalScriptContext) callback.getCtx(), 3);
        } finally {
            proceed.countDown();
        }
        awaitThread(callback.getLockThread());
        awaitThread(externalStop);
        assertNull(event.getString("late"));

        assertEquals("yes", event.getString("stop"));
        assertNull(event.getString("after"));
        assertTrue(core.eventRegistry.getListeners(trigger).isEmpty());
        assertFalse(core.services.isCrashed(name));
        assertTrue(core.profile.errors.isEmpty(), core.profile.errors.toString());
        core.services.unregisterService(name);
    }

    @Test
    void stopRequestedFromAServiceStopHookDoesNotReenterShutdown(@TempDir Path temp) throws Exception {
        String name = "StopScriptTestStopHook";
        core.profile.errors.clear();
        Path script = temp.resolve("service.js");
        Files.writeString(script, """
                event.stopListener = JavaWrapper.methodToJava(() => {
                  JsMacros.stopScript();
                  event.putString('stop', 'yes');
                });
                event.putString('ready', 'yes');
                """);
        assertTrue(core.services.registerService(name, new ServiceTrigger(script, false)));
        core.services.startService(name);
        EventService event = core.services.getServiceData(name);
        long deadline = System.nanoTime() + 10_000_000_000L;
        while (event.getString("ready") == null && System.nanoTime() < deadline) Thread.sleep(10);
        assertEquals("yes", event.getString("ready"));

        Thread stop = new Thread(() -> core.services.stopService(name));
        stop.setDaemon(true);
        stop.start();
        awaitThread(stop);
        assertEquals("yes", event.getString("stop"));
        assertFalse(core.services.isRunning(name));
        assertTrue(core.profile.errors.isEmpty(), core.profile.errors.toString());
        core.services.unregisterService(name);
    }
}
