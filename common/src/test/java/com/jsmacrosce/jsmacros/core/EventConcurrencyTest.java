package com.jsmacrosce.jsmacros.core;

import com.jsmacrosce.jsmacros.core.config.CoreConfigV2;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.event.Event;
import com.jsmacrosce.jsmacros.core.event.EventDispatch;
import com.jsmacrosce.jsmacros.core.event.IEventListener;
import com.jsmacrosce.jsmacros.core.event.impl.EventCustom;
import com.jsmacrosce.jsmacros.core.language.BaseScriptContext;
import com.jsmacrosce.jsmacros.core.language.ContextCloseTest;
import com.jsmacrosce.jsmacros.core.language.EventContainer;
import com.jsmacrosce.jsmacros.core.library.impl.FJsMacros;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;

public final class EventConcurrencyTest {
    private static final String NAME = "EventConcurrency";
    private final BlockingQueue<Throwable> errors = new LinkedBlockingQueue<>();
    private final Core<?, ?> core;
    private final BaseScriptContext<?> context;
    private final FJsMacros api;

    private EventConcurrencyTest() throws Exception {
        core = ContextCloseTest.core(errors::add);
        core.eventRegistry.addEvent(NAME);
        context = new BaseScriptContext<Object>(core, null, null) {
            @Override public boolean isMultiThreaded() { return false; }
        };
        api = new FJsMacros(context);
    }

    public static void run() throws Exception {
        EventConcurrencyTest suite = new EventConcurrencyTest();
        suite.bindingsAndDeadlines();
        suite.snapshotsAndJoinability();
        suite.onceRace();
        suite.arrivalAtSuspension();
        suite.remoteReleaseRestoresCreatorAccess();
        suite.interruptedDispatch();
        suite.releaseCallbackOrder();
        suite.cancellationRoutes();
        suite.failureCleanup();
        suite.removalDuringFilter();
        suite.joinedProducers();
        suite.overflowReleasesEveryCandidate();
        check(suite.errors.isEmpty(), suite.errors.toString());
        System.out.println("EventConcurrency: delivery, registration and wait races passed");
        String burst = System.getenv("JSMACROS_EVENT_BURST");
        if (burst != null) suite.bursts(Integer.parseInt(burst));
    }

    private void bindingsAndDeadlines() throws Exception {
        var first = new EventContainer<>(context);
        var next = new EventContainer<>(context);
        Thread thread = Thread.currentThread();
        first.prepare(true, true);
        next.prepare(true, true);
        first.setLockThread(thread);
        next.setLockThread(thread);
        check(core.profile.checkJoinedThreadStack(), "missing main-thread restriction");
        AtomicInteger calls = new AtomicInteger();
        first.onRelease(() -> {
            check(!Thread.holdsLock(first) && !Thread.holdsLock(context), "release under monitor");
            first.releaseLock();
            calls.incrementAndGet();
        });
        first.releaseLock();
        check(calls.get() == 1 && context.getBoundEvents().get(thread) == next, "late release erased newer binding");
        check(core.profile.checkJoinedThreadStack(), "late release erased remaining dependency");
        EventLockWatchdog.expire(core, first, null, 0);
        check(!context.isContextClosed(), "losing deadline closed the script");
        next.releaseLock();
        check(!core.profile.checkJoinedThreadStack(), "last dependency still tracked");

        var pending = new EventContainer<>(context);
        pending.prepare(true, true);
        pending.releaseLock();
        check(!pending.filterOn(thread) && !pending.accept(), "released candidate rebound");
        clean();

        var stopped = new CountDownLatch(1);
        var blocked = new CountDownLatch(1);
        var timed = new BaseScriptContext<Object>(core, null, null) {
            @Override public boolean isMultiThreaded() { return false; }
            @Override protected void doSubclassClose() { stopped.countDown(); await(blocked); }
        };
        var lock = new EventContainer<>(timed);
        var late = new EventContainer<>(timed);
        lock.prepare(true, true);
        late.prepare(true, true);
        AtomicInteger disabled = new AtomicInteger();
        IEventListener listener = new IEventListener() {
            @Override public EventContainer<?> trigger(BaseEvent event) { return null; }
            @Override public void off() { disabled.incrementAndGet(); }
        };
        var hookFinished = new CountDownLatch(1);
        lock.onRelease(() -> {
            await(stopped);
            hookFinished.countDown();
        });
        try {
            EventLockWatchdog.expire(core, lock, listener, 0);
            await(stopped);
            check(!lock.isLocked() && !late.isLocked(), "timeout missed a pending delivery");
            check(!new EventContainer<>(timed).prepare(true, true), "closed context admitted work");
            EventLockWatchdog.expire(core, lock, listener, 0);
            check(disabled.get() == 1, "timeout repeated cleanup");
            await(hookFinished);

            // The first runtime is still closing. A second deadline must still
            // release a third-party listener with no associated script.
            var standalone = new EventContainer<>(null);
            var released = new CountDownLatch(1);
            standalone.onRelease(released::countDown);
            new EventDispatch(
                    new EventCustom(core, NAME), true, false, listener, 0).prepare(standalone);
            await(released);
            check(errors.poll(5, TimeUnit.SECONDS) instanceof EventLockWatchdog.WatchdogException, "second deadline stalled");
            check(disabled.get() == 2 && !standalone.isLocked(), "standalone timeout missed cleanup");
        } finally {
            blocked.countDown();
        }
        check(errors.poll(5, TimeUnit.SECONDS) instanceof EventLockWatchdog.WatchdogException, "missing timeout report");
    }

    private void snapshotsAndJoinability() {
        var order = new ArrayList<String>();
        IEventListener wildcard = e -> { order.add("wildcard"); return null; };
        core.eventRegistry.addEvent(NAME, true);
        IEventListener named = new IEventListener() {
            @Override public boolean joinRequested() { return true; }
            @Override public EventContainer<?> trigger(BaseEvent event) {
                check(!event.canModify(), "custom event inherited a registry join flag");
                order.add("named");
                core.eventRegistry.addListener("ANYTHING", wildcard);
                return null;
            }
        };
        core.eventRegistry.addListener(NAME, named);
        var event = new EventCustom(core, NAME);
        event.trigger();
        check(order.equals(List.of("named", "wildcard")), "wrong snapshot order " + order);
        check(event.canModify(), "creator lost access");
        var ignored = core.config.getOptions(CoreConfigV2.class).anythingIgnored;
        ignored.add(NAME);
        event.trigger();
        check(order.size() == 3 && order.getLast().equals("named"), "ignored event reached wildcard");
        ignored.remove(NAME);
        core.eventRegistry.removeListener(NAME, named);
        core.eventRegistry.removeListener("ANYTHING", wildcard);
    }

    private void arrivalAtSuspension() throws Exception {
        var arrival = new EventCustom(core, NAME);
        var suspending = new BaseScriptContext<Object>(core, null, null) {
            @Override public boolean isMultiThreaded() { return false; }
            @Override public void wrapSleep(SleepRunnable sleep) throws InterruptedException {
                arrival.trigger();
                sleep.run();
            }
        };
        var result = start(() -> new FJsMacros(suspending).waitForEvent(NAME)).get(5, TimeUnit.SECONDS);
        check(result.event == arrival && result.context.isLocked(), "lost arrival at suspension");
        result.context.releaseLock();
        check(suspending.eventListeners.isEmpty() && suspending.getBoundEvents().isEmpty(), "suspending task leaked");
        clean();
    }

    private void remoteReleaseRestoresCreatorAccess() throws Exception {
        var occurrence = new EventCustom(core, NAME);
        var result = api.waitForEvent(NAME, null, before(() -> {
            occurrence.trigger();
            occurrence.putString("state", "updated");
            var later = new EventCustom(core, NAME);
            for (int i = 0; i < 1024; i++) later.trigger();
        }));
        check(result.event == occurrence && "updated".equals(occurrence.getString("state")), "lost first live event");
        check(!occurrence.canModify(), "creator bypassed read-only wait result");
        start(() -> {
            result.context.releaseLock();
            return null;
        }).get(5, TimeUnit.SECONDS);
        check(occurrence.canModify(), "remote release hid custom creator rights");
        occurrence.putString("next", "ready");
        clean();
    }

    private void interruptedDispatch() throws Exception {
        var ready = new CountDownLatch(1);
        var released = new CountDownLatch(1);
        var handle = new EventContainer<>(context);
        var listener = new IEventListener() {
            @Override public boolean joinRequested() { return true; }
            @Override public EventContainer<?> trigger(BaseEvent e) {
                handle.onRelease(released::countDown);
                ready.countDown();
                return handle;
            }
        };
        core.eventRegistry.addListener(NAME, listener);
        var occurrence = new EventCustom(core, NAME);
        occurrence.joinable = true;
        var interrupted = new FutureTask<>(() -> {
            occurrence.trigger();
            return Thread.currentThread().isInterrupted();
        });
        Thread producer = Thread.ofPlatform().daemon().start(interrupted);
        await(ready);
        producer.interrupt();
        check(interrupted.get(5, TimeUnit.SECONDS), "dispatcher lost interrupt status");
        check(!handle.isLocked() && released.getCount() == 0, "dispatcher resumed with live delivery");
        core.eventRegistry.removeListener(NAME, listener);
        clean();
    }

    private void releaseCallbackOrder() throws Exception {
        var order = new CopyOnWriteArrayList<String>();
        var queued = new CountDownLatch(1);
        var handle = new EventContainer<>(context);
        handle.onRelease(() -> order.add("hook"));
        var waiter = start(() -> {
            synchronized (handle) {
                queued.countDown();
                handle.awaitLock(() -> {
                    check(!Thread.holdsLock(handle), "release callback holds the delivery monitor");
                    handle.releaseLock();
                    order.add("callback");
                });
            }
            order.add("return");
            return null;
        });
        await(queued);
        // Acquiring the monitor here proves the waiter has reached Object.wait().
        handle.releaseLock();
        waiter.get(5, TimeUnit.SECONDS);
        check(order.equals(List.of("callback", "hook", "return")), "release order " + order);
        clean();
    }

    private void onceRace() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        var listener = api.once(NAME, new Callback<>() {
            @Override public void accept(BaseEvent e, EventContainer<?> h) {
                check(!e.canModify() && h.isLocked(), "callback lost read-only scope");
                calls.incrementAndGet();
            }
        });
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);
        Callable<EventContainer<?>> producer = () -> {
            ready.countDown();
            await(start);
            return listener.trigger(new EventCustom(core, NAME));
        };
        var a = start(producer);
        var b = start(producer);
        await(ready);
        start.countDown();
        var one = a.get(5, TimeUnit.SECONDS);
        var two = b.get(5, TimeUnit.SECONDS);
        check((one == null) != (two == null), "once produced two deliveries or none");
        var worker = (one != null ? one : two).getLockThread();
        worker.join(5000);
        check(!worker.isAlive() && calls.get() == 1, "once did not run exactly once");
        check(listener.trigger(new EventCustom(core, NAME)) == null, "stale registration claimed a callback");
        clean();
    }

    private void cancellationRoutes() throws Exception {
        for (int route = 0; route < 7; route++) {
            var ready = new CountDownLatch(1);
            var result = start(() -> {
                try {
                    api.waitForEvent(NAME, null, before(ready::countDown));
                    return false;
                } catch (InterruptedException expected) {
                    return true;
                }
            });
            await(ready);
            var listener = api.listeners(NAME).getFirst();
            switch (route) {
                case 0 -> listener.off();
                case 1 -> check(api.off(listener), "off(listener)");
                case 2 -> check(api.off(NAME, listener), "off(event, listener)");
                case 3 -> api.disableScriptListeners(NAME);
                case 4 -> api.disableScriptListeners();
                case 5 -> api.disableAllListeners(NAME);
                case 6 -> api.disableAllListeners();
            }
            check(result.get(5, TimeUnit.SECONDS), "removal lost via route " + route);
            check(!api.off(listener), "repeat removal succeeded");
            clean();
        }
    }

    private void failureCleanup() throws Exception {
        var failure = new IllegalArgumentException("test");
        var event = new EventCustom(core, NAME);
        event.cancelable = true;
        for (boolean hookFails : new boolean[]{true, false}) {
            var handles = new ArrayList<EventContainer<?>>();
            try {
                api.waitForEvent(NAME, true, filter(e -> {
                    check(!e.canModify(), "filter can write");
                    throw failure;
                }), before(() -> {
                    var listener = api.listeners(NAME).getFirst();
                    handles.add(listener.trigger(event));
                    handles.add(listener.trigger(event));
                    if (hookFails) throw failure;
                }));
                throw new AssertionError("wait ignored exception");
            } catch (RuntimeException thrown) {
                check((hookFails ? thrown : thrown.getCause()) == failure, "lost cause " + thrown);
            }
            check(handles.stream().noneMatch(EventContainer::isLocked), "wait failure stranded a dispatcher");
            clean();
        }
    }

    private void removalDuringFilter() throws Exception {
        var ready = new CountDownLatch(1);
        var filtering = new CountDownLatch(1);
        var resume = new CountDownLatch(1);
        var waiter = start(() -> {
            try {
                api.waitForEvent(NAME, true, filter(e -> {
                    filtering.countDown();
                    await(resume);
                    return true;
                }), before(ready::countDown));
                return false;
            } catch (InterruptedException expected) {
                return true;
            }
        });
        await(ready);
        var listener = api.listeners(NAME).getFirst();
        var event = new EventCustom(core, NAME);
        event.joinable = true;
        var active = listener.trigger(event);
        await(filtering);
        var pending = listener.trigger(event);
        active.onRelease(() -> check(!pending.isLocked(), "release callback ran before pending dispatchers woke"));
        try {
            listener.off();
            check(!active.isLocked() && !pending.isLocked(), "blocked filter kept dispatchers");
            check(!waiter.isDone(), "removal interrupted the running predicate");
        } finally {
            resume.countDown();
        }
        check(waiter.get(5, TimeUnit.SECONDS), "late predicate claimed the wait");
        clean();
    }

    private static <T> FutureTask<T> start(Callable<T> task) {
        var result = new FutureTask<>(task);
        Thread.ofPlatform().daemon().start(result);
        return result;
    }

    private void await(CountDownLatch latch) {
        try {
            check(latch.await(5, TimeUnit.SECONDS), "stalled, bindings " + context.getBoundEvents()
                    + ", listeners " + api.listeners(NAME) + ", threads " + context.getBoundThreads());
        } catch (InterruptedException interrupted) {
            throw new AssertionError(interrupted);
        }
    }

    private void joinedProducers() throws Exception {
        var dispatchers = new ArrayList<FutureTask<Boolean>>();
        var seen = new ArrayList<String>();
        var result = api.waitForEvent(NAME, true, filter(event -> {
            check(core.profile.checkJoinedThreadStack(), "filter lost main-thread restriction");
            check(!event.canModify(), "filter can edit joined candidate");
            String value = ((EventCustom) event).getString("value");
            seen.add(value);
            return value.equals("winner");
        }), before(() -> {
            var listener = api.listeners(NAME).getFirst();
            for (String value : List.of("rejected", "winner", "unused")) {
                var offered = new CountDownLatch(1);
                dispatchers.add(start(() -> {
                    var occurrence = new EventCustom(core, NAME);
                    occurrence.cancelable = true;
                    occurrence.putString("value", value);
                    // Pause between offering and awaiting to control queue admission
                    // without relying on a particular producer's thread state.
                    occurrence.beginDispatch(Thread.currentThread());
                    try {
                        var handle = listener.dispatch(new EventDispatch(occurrence, true, true, listener, -1));
                        offered.countDown();
                        handle.awaitDispatch();
                        return occurrence.isCanceled();
                    } finally {
                        occurrence.endDispatch();
                    }
                }));
                await(offered);
            }
        }));
        try {
            check(seen.equals(List.of("rejected", "winner")), "wrong candidate order " + seen);
            check(!dispatchers.getFirst().get(5, TimeUnit.SECONDS), "rejected event changed");
            check(!dispatchers.getLast().get(5, TimeUnit.SECONDS), "unused event changed");
            check(!dispatchers.get(1).isDone(), "winner released by subscription cleanup");
            check(core.profile.checkJoinedThreadStack() && result.event.canModify(), "winner lost joined access");
            result.event.cancel();
        } finally {
            result.context.releaseLock();
        }
        check(dispatchers.get(1).get(5, TimeUnit.SECONDS), "dispatcher missed cancellation");
        check(!core.profile.checkJoinedThreadStack() && !result.event.canModify(), "winner survived release");
        clean();
    }

    private void overflowReleasesEveryCandidate() throws Exception {
        var handles = new ArrayList<EventContainer<?>>();
        try {
            api.waitForEvent(NAME, true, filter(e -> true), before(() -> {
                IEventListener listener = api.listeners(NAME).getFirst();
                EventCustom event = new EventCustom(core, NAME);
                event.joinable = true;
                for (int i = 0; i < 1024; i++) handles.add(listener.trigger(event));
                check(handles.getFirst().isLocked(), "overflow before reaching capacity");
                check(listener.trigger(event) == null, "overflow should decline the event");
            }));
            throw new AssertionError("overflow silently accepted a candidate");
        } catch (IllegalStateException expected) {
            String message = expected.getMessage();
            check(message.contains("waitForEvent(" + NAME + ") was cancelled")
                    && message.contains("1024 pending events") && message.contains("slow filters"), message);
        }
        check(handles.stream().noneMatch(EventContainer::isLocked), "overflow stranded a dispatcher");
        clean();
    }

    private void clean() {
        check(api.listeners(NAME).isEmpty(), "leaked registry entry");
        check(context.eventListeners.isEmpty(), "leaked context registration");
        check(context.getBoundEvents().isEmpty(), "leaked bindings " + context.getBoundEvents());
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private class Callback<T, U, R> extends MethodWrapper<T, U, R, BaseScriptContext<?>> {
        Callback() { super(context); }
        @Override public void run() { throw new AssertionError(); }
        @Override public void accept(T t) { throw new AssertionError(); }
        @Override public void accept(T t, U u) { throw new AssertionError(); }
        @Override public R apply(T t) { throw new AssertionError(); }
        @Override public R apply(T t, U u) { throw new AssertionError(); }
        @Override public R get() { throw new AssertionError(); }
        @Override public boolean test(T t) { throw new AssertionError(); }
        @Override public boolean test(T t, U u) { throw new AssertionError(); }
        @Override public int compare(T a, T b) { throw new AssertionError(); }
    }

    private Callback<BaseEvent, Object, Boolean> filter(Predicate<BaseEvent> filter) {
        return new Callback<>() {
            @Override public boolean test(BaseEvent value) { return filter.test(value); }
        };
    }

    private Callback<Object, Object, Object> before(Runnable hook) {
        return new Callback<>() {
            @Override public void run() { hook.run(); }
        };
    }

    // Small payload models let this run without a Minecraft client or a network connection.
    @Event("Tick")
    private class Tick extends BaseEvent {
        Tick() { super(core); }
    }

    @Event(value = "RecvPacket", cancellable = true)
    private class Packet extends BaseEvent {
        final byte[] payload = new byte[4096];
        Packet() { super(core); }
    }

    private static long liveHeap() {
        System.gc();
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }

    private void bursts(int count) throws Exception {
        core.eventRegistry.addEvent(Tick.class);
        core.eventRegistry.addEvent(Packet.class);
        var ignored = core.config.getOptions(CoreConfigV2.class).anythingIgnored;
        for (String name : new String[]{"Tick", "RecvPacket", "ANYTHING"}) {
            if (name.equals("ANYTHING")) ignored.clear();
            for (int round = 0; round < 3; round++) {
                long[] times = new long[count];
                AtomicInteger depth = new AtomicInteger();
                var result = api.waitForEvent(name, filter(e -> depth.incrementAndGet() == count), before(() -> {
                    var threads = ManagementFactory.getThreadMXBean();
                    long started = threads.getTotalStartedThreadCount();
                    long baseline = liveHeap();
                    for (int i = 0; i < count; i++) {
                        BaseEvent occurrence = name.equals("Tick") || name.equals("ANYTHING") && i % 2 == 0
                                ? new Tick() : new Packet();
                        long start = System.nanoTime();
                        occurrence.trigger();
                        times[i] = System.nanoTime() - start;
                    }
                    long retained = liveHeap() - baseline;
                    Arrays.sort(times);
                    System.out.printf("%s depth=%d retained=%d newThreads=%d p50=%dns p99=%dns%n",
                            name, count, retained, threads.getTotalStartedThreadCount() - started,
                            times[count / 2], times[count * 99 / 100]);
                }));
                check(depth.get() == count, "missing burst candidates");
                result.context.releaseLock();
            }
        }
    }
}
