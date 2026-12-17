event.cancel()
JsMacros.once("SendMessage", true, JavaWrapper.methodToJavaAsync((e, handle) => {
    if (handle.isLocked() && e.canModify() && e.getMessage() === "test") e.cancel()
}))
JsMacros.once("RecvPacket", true, JavaWrapper.methodToJava((e, handle) => {
    if (handle.isLocked() && e.canModify() && e.getPacket() !== null) e.cancel()
}))
