# Event delivery checks

## Client smoke test

Use a disposable checkout. **This profile closes the game automatically.**
It waits for a real tick, then dispatches local key, chat and packet events.
Only the key press should run the macro. That macro cancels the press and
installs the two one-shot listeners. The chat and packet checks exercise
joined callbacks using both kinds of JavaScript wrapper. No server is needed.
This checks dispatch in the client and leaves the underlying network and
keyboard input paths untested.

From the checkout root, use fresh run directories so existing settings stay intact.

```sh
for loader in fabric neoforge; do
  for version in 1.21.5 26.1.2; do
    config="$loader/versions/$version/run/config/jsMacros"
    mkdir -p "$(dirname "$config")"
    mkdir "$config" || exit 1
    cp -R docs/testing/event-delivery/options.json docs/testing/event-delivery/Macros "$config/"
  done
done
./gradlew --no-parallel --continue :fabric:1.21.5:runClient :neoforge:1.21.5:runClient \
  :fabric:26.1.2:runClient :neoforge:26.1.2:runClient
```

Require a successful Gradle exit and one `JSMACROS_TEST passed` per client.
Check the console for `JSMACROS_TEST failed` even if the game exited normally.

## Queue measurements

```sh
JSMACROS_EVENT_BURST=1024 ./gradlew :common:1.21.5:testEventDelivery --rerun
```

The optional burst in `EventConcurrencyTest` holds the consumer in its hook
until it has raised every event. The filter counts arrivals and accepts the
last one. Each run prints the depth, estimated retained bytes after GC, number
of threads started and median and 99th percentile dispatch times. Use the later
rounds to compare changes on the same machine. GC and JIT activity affect the
measurements, so these values are diagnostics, not pass thresholds.

A pre-limit run with 16,384 packet events retaining 4 KiB each kept about
68 MiB live for one wait. At 1,024 arrivals the same model retained about
4.2 MiB. Tick events retained about 213 KiB and a mixed `ANYTHING` burst
about 2.2 MiB. None started extra threads. The 1,024 limit bounds queued
references per filtered or join-requesting wait. Larger real payloads or
concurrent waits can retain more memory. The regular suite checks that
overflow fails the wait and releases its deliveries.
