// Disposable client profile. This script closes the game when the checks finish.
const out = Java.type("java.lang.System").out

function checkDelivery(occurrence, expected) {
    occurrence.trigger()
    const name = occurrence.getEventName()
    out.println("JSMACROS_TEST " + name + " cancelled=" + occurrence.isCanceled())
    if (occurrence.isCanceled() !== expected) throw Error(name + " expected cancelled=" + expected)
}

out.println("JSMACROS_TEST started")
try {
    // Let the game finish loading resources before the test can shut it down.
    Client.waitTick(3)
    while (Client.getMinecraft().getOverlay() !== null) Client.waitTick()
    const tick = JsMacros.waitForEvent("Tick")
    if (tick.event.canModify()) throw Error("tick writable")
    tick.context.releaseLock()
    out.println("JSMACROS_TEST tick")

    const impl = "com.jsmacrosce.jsmacros.client.api.event.impl."
    const Key = Java.type(impl + "EventKey")
    const Message = Java.type(impl + "EventSendMessage")
    const Packet = Java.type(impl + "EventRecvPacket")
    const Health = Java.type("net.minecraft.network.protocol.game.ClientboundSetHealthPacket")
    checkDelivery(new Key(0, "key.keyboard.j", ""), false)
    checkDelivery(new Key(1, "key.keyboard.j", ""), true)
    checkDelivery(new Message("test"), true)
    checkDelivery(new Packet(new Health(10, 10, 5)), true)
    out.println("JSMACROS_TEST passed")
} catch (err) {
    out.println("JSMACROS_TEST failed " + err + " " + err.stack)
} finally {
    Client.exitGamePeacefully()
}
