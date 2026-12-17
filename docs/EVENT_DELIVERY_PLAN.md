# Script scheduling and event delivery

This is an implementation proposal. A script should be able to subscribe, start an action, and wait for the first matching result even if the action fires the event immediately. The game should only wait when it has agreed to give the script a chance to change the result. Stopping the script must let every blocked caller finish.

Keep the script APIs. Make the runtime responsible for **when a task can run**, the dispatcher responsible for **whether the caller waits**, and each delivery responsible for **how long the script may write**. A subscription decides which deliveries it accepts.

## Start with a reproducible split

1. **Upgrade the dependencies and packaging.** An isolated GraalVM 25.6.5.1 build with only the dependency and packaging changes produced the shared, JavaScript and Python JARs. On the extension core target (1.21.5), four existing JavaScript stop tests failed with `The TruffleContext must be entered`. Two involved services and two involved event waits. Treat the upgrade and the next change as a release unit until those tests pass.
2. **Repair suspension and cancellation.** Keep the original event handoff for this step. Move only the blocking acquire into `wrapSleep`. This small boundary change lets us validate the runtime independently of the event redesign.
3. **Unify delivery and cleanup.** Migrate ordinary callbacks and profile triggers before replacing the wait handoff. Exercise each change against the same concurrency tests.

The split has been tested in temporary builds. The new listener passed its 13 tests with the previous scheduler on Graal 24 and 25. With Graal 25, the full runtime prototype plus the original listener with only its acquire inside `wrapSleep` passed all 12 existing JavaScript stop tests in four runs. A smaller experiment that only swapped in Truffle suspension and kept the old scheduling rules stalled on repeat. This establishes a useful starting point. It does not establish that every part of the prototype is necessary.

### Why keep synchronous waits?

Scripts expect to continue on the next line with the same local variables. A single executor running each script to completion would block callbacks needed to satisfy the script's own waits. Pumping callbacks recursively on the waiting thread would introduce nested script execution and change priority and exception behavior. Keep the suspended call stack and let another task run while it waits. A future or latch can signal one completion, but filtered waits also need to retain later candidates while the first predicate runs.

## 1. Give each script context one scheduler

Today the main script, synchronous wrappers, asynchronous wrappers and sleeping tasks each manipulate the queue. The head can change while another thread is unwinding. A bound thread can also be asleep, so membership in the context's thread set is insufficient authority to enter guest code.

Move those operations behind a scheduler owned by `GraalScriptContext`. Both `GraalLanguageDefinition.exec` paths and `FWrapper` use the same task entry and exit routine. Keep language-specific code in the Graal extension. Common code continues to call `BaseScriptContext.wrapSleep`.

| Operation | Scheduler responsibility |
| --- | --- |
| Enter | Register a task with a stable identity and priority. Wait until selected, check closure again, and enter Graal. A synchronous call on the current active task may run inline. |
| Suspend | Leave the runtime safely, relinquish the current turn, and run only the blocking Java operation. A sleep, tick wait, main-thread handoff, service completion or event arrival all use this path. |
| Resume | Enqueue at the adjusted priority. Preserve FIFO among equal priorities in queue admission order. A normal interrupt is reported once after regaining a turn. |
| Finish | In a finally block, release the task's delivery, leave any successful runtime entry, remove this exact task and signal the next eligible task. Exit failures must still run cleanup. |
| Stop | Reject new work, wake queued tasks, and cancel suspended and executing guest calls. A cancelled task may regain runtime access to unwind, without resuming normal script work. |

Keep scheduling order and exclusive runtime access as separate invariants inside this one component. During shutdown several suspended calls can wake together. Serialize their re-entry even when normal priority ordering is no longer applicable. Never hold the queue monitor across guest calls, a blocking operation or runtime close. In particular, self-stop must relinquish exclusive access before waiting for suspended calls to unwind.

Use the existing `ScriptTaskInstrument` prototype to isolate Truffle's `leaveAndEnter` and interruption handling. Test instrument discovery from the packaged extension class loader. Keep the distinction between an ordinary Java interrupt and runtime cancellation. Do not suppress assertions, match the new error text or clear an unrelated caller's interrupt to make tests pass.

Keep owned workers separate from borrowed game or network threads. A stop may interrupt owned workers. A borrowed callback must unwind through the runtime and return without a new interrupt flag. Retain the existing service stop hook and post-stop ordering. A second stop must neither re-enter the hooks nor wait for itself.

Initially keep the public `tasks` field and priority APIs compatible. Move queue mutations out of wrappers. Track each queued entry directly so cancellation can remove it without searching by thread or polling another task's entry. Change the public queue type only with a separate compatibility decision.

## 2. Decide delivery once

Consolidate the duplicated paths in `BaseProfile.triggerEvent`. Resolve the custom or built-in name, visit the named snapshot, then take the `ANYTHING` snapshot unless ignored. Preserve insertion order, disabled macros, key predicates, existing event filters and the same-context join guard. Keep registry locks out of callback execution.

For each eligible listener, capture the event reference, effective join decision, whether the main thread is waiting, and the watchdog deadline. Compute joinability using the existing registry rule, including flags on the actual custom event. Pass that decision to built-in listeners through an internal dispatch method. Retain `IEventListener.trigger(BaseEvent)`, its nullable return, and the synchronous read-only marker for third-party listeners. Keep direct invocation working for existing Java callers.

Use the existing `EventContainer` as the release handle. Avoid a second independent lock or completion flag for the same delivery. A container used for script completion or a main-thread task does not automatically grant event write access.

| Phase | What is allowed |
| --- | --- |
| Pending | A joined dispatcher can already wait and time out. No thread binding or write permission exists. |
| Filtering | The selected task owns the binding and inherits any main-thread wait restriction. The predicate sees a read-only event, including when it created the custom event. |
| Accepted | A joined delivery permits checked writes while the handle remains locked. A read-only result still has a releasable context for compatibility. Ordinary callbacks can skip filtering. |
| Released | Final state. A late filter result cannot restore access or claim the wait. |

Create and initialize the handle before publishing work. Use the pool's before-run hook for a known worker. For a queued wait, bind only when the waiter takes that candidate. Centralize binding and main-thread tracking so a fast callback cannot run before those checks apply. Replace unconditional map removal with removal by thread **and handle identity**. Track overlapping main-thread dependencies by owner so releasing one cannot clear another.

Record outstanding joined handles in the owning context before a worker or subscription can see them. Admission and closing must be mutually exclusive. A closing context rejects new deliveries and takes a snapshot of outstanding ones, including work with no thread yet. Release the snapshot outside the context monitor. Keep the thread map as a lookup for the current binding. This covers direct context close as well as explicit script stop.

Keep checked mutation and revocation under the same delivery lock. Close the write window before dispatch continues on release, interruption, timeout or context close. Under the lock, change state once and detach work for cleanup. Perform callbacks, listener removal and runtime shutdown outside internal monitors. Preserve public callback ordering and test re-entrant release. Clean thread-local delivery markers on the owning task. A remote release can invalidate a handle immediately but cannot pop another thread's stack. Preserve nested deliveries and custom creator rights between dispatches.

Replace the two watcher threads per joined event with a shared deadline scheduler. Arm it before publishing joined work and cancel the timer on release. Timeout and normal release must compete for the same terminal transition. Only the winning timeout schedules listener shutdown and logging on a worker. A slow runtime close must not block other deadlines. Use a condition loop for internal waits and restore dispatcher interruption after revoking access. Reuse this waiting logic in `WrappedScript` while preserving its distinct result and async rules.

## 3. Share registration and callback handling

Give script registrations one idempotent removal path. Route listener handles, both `JsMacros.off` overloads, bulk disable, context stop and service cleanup through it. Today removing a registry entry alone can strand a waiter. Detach from registry and context ownership, then notify the subscription outside both monitors. Preserve the service option that retains listeners owned by other runs and the separate behavior of disabling a profile macro.

Combine the anonymous `on` and `once` implementations. Keep the existing filter and callback failure policies. For `once`, atomically claim the first eligible occurrence before scheduling it. Two dispatchers may already hold snapshots containing the same listener. A stale snapshot cannot deliver a second callback. Removing a registration prevents future claims. It does not revoke a delivery already handed to a script. Stop and timeout can revoke that delivery separately.

Schedule script callbacks once. Install the delivery scope around the actual guest invocation, including an asynchronous wrapper, and release in its finally block. Preserve wrapper priorities, requested thread overrides and result-returning calls. Test that a read-only callback is still read-only when an async wrapper would previously have scheduled a second worker.

## 4. Make waiting a subscription with a single consumer

Keep `FJsMacros.waitForEvent` as the public entry point. Its special responsibility is selecting the first matching occurrence and transferring that delivery to the waiting task. A callback-based `once` cannot make this choice before a script predicate has run.

1. Register before calling `runBeforeWaiting`. Invoke that wrapper with the runtime available, preserving its normal sync or async semantics. Release the previous bound event after the hook and before blocking. Always unregister on failure or interruption.
2. The producer offers one occurrence and returns immediately. Return the joined handle to dispatch or `null` for read-only delivery. Never wait in `trigger` for the predicate. A read-only event fired synchronously by the hook is already available when the hook returns. Keep rejecting impossible joins back into the same single-threaded context.
3. Under one subscription monitor, select arrivals in admission order. When empty, drop the monitor before entering `wrapSleep`. Inside the blocking Java operation, reacquire the monitor and wait in a loop while empty and open. This covers an arrival between the initial check and suspension. Keep the current candidate reachable by cancellation and drop the monitor before binding or calling the script.
4. Skip an expired candidate. Run the optional predicate on the waiting task with a read-only scope. Rejection releases that candidate and continues. A predicate exception retains its cause, closes the subscription and releases all outstanding handles.
5. Accept only if the subscription is still open and the delivery still live. Make claim and transfer atomic with respect to cancellation. If the dispatcher already withdrew the candidate, continue waiting. On success, detach the winner, close admission, release losers and return the original event and its handle. Cleanup must never release the winner on a normal return.
6. If removal wins, wake the waiter and release the current and queued candidates even when a predicate is blocked. The waiter reports interruption at its next safe point. Only context shutdown cancels running guest code. Make the subscription-to-delivery lock order explicit and never call back into the subscription while holding the delivery lock.

For a plain read-only wait without a predicate, one slot suffices. For filtered waits or revocable joined candidates, use a FIFO. Keep live event references as the API promises. Reusing a mutable custom event can change what a delayed consumer observes.

**Proposed queue limit.** A slow filter cannot simultaneously guarantee lossless delivery, bounded memory and nonblocking producers. Measure queue depth and retained data with tick, packet and `ANYTHING` bursts. Choose a per-wait limit from those results. At capacity, fail that wait explicitly, release its handles and report the event name and limit to the waiter. Avoid silent drops and blocking the game. This is a new observable failure mode and needs documentation and a regression test before enabling it.

## Validation and rollout

Keep fast race tests in common Java using latches, a controllable deadline and a fake script context. Use JavaScript and Python integration tests for runtime entry, suspension and actual callback execution. Run every stage against an export of its own index so later working-tree changes cannot hide regressions.

| Change | Checks before moving on |
| --- | --- |
| Runtime | All existing stop tests, then repeated self-stop with several sleepers, queued cancellation, external stop during execution, a caught interrupt followed by another sleep, a borrowed callback, and service shutdown from inside and outside a hook. Check no task entries or unintended errors remain. |
| Delivery | Exercise release before bind, interruption before and after acceptance, timeout racing release, a late release after a new binding, nested custom dispatch, named and wildcard listeners, and a synchronous third-party listener. Assert write access and main-thread restrictions at each point. |
| Registration | Race two producers against `once`, unregister from a callback, remove a wait through each public route, and stop a service with shared listeners. Verify registry, context and bound-event cleanup. |
| Wait | Trigger twice inside the hook, reject the first, accept the second and queue a third. Repeat with joined producers, a throwing hook, a throwing filter, a blocked filter, nested waits, a same-context producer and an overloaded queue. Check every losing dispatcher returns and the winner stays writable until release. |
| Packaging and clients | Check JAR descriptors against embedded files, load the packaged instrument in both languages, and exercise chat cancellation, a packet callback, key macros and a tick wait on both loaders across the 1.21.x and 26.x boundary. Compare thread counts, queue depth and dispatch latency under load. |

Run the shared regression tasks without switching the active Stonecutter version.

```sh
./gradlew --continue :common:1.21.5:testEventDelivery :common:1.21.5:testContextClose \
  :common:1.21.5:testBuiltinEventJoinability :extension:test :extension:graal:test \
  :extension:graal:js:test :extension:graal:python:test \
  :extension:graal:js:jar :extension:graal:python:jar
```

Keep concurrency tests deterministic by controlling the handoff points. Use elapsed time only as a final hang guard. Record the active task, pending deliveries and owning threads on failure. Check interruption by behavior and exception type so a different JVM message does not turn a valid wake-up into a failed test.
