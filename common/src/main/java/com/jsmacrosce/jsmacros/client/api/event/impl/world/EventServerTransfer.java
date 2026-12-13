package com.jsmacrosce.jsmacros.client.api.event.impl.world;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.JsMacrosClient;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.event.Event;

import java.util.Map;

/**
 * Fires after the client accepts a transfer request from the current server and begins
 * connecting to the new server. This event arrives after the connection has disconnected
 * and while the new connection is starting.
 * <p>
 * On Minecraft 26.4 and later, it includes the query properties sent with the target address.
 * 
 * <pre>
 * JsMacros.on("ServerTransfer", JavaWrapper.methodToJava(function (event) {
 *   Chat.log(`transferring to ${event.host}:${event.port}`);
 * }));
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Network/Chat")
@Event(value = "ServerTransfer")
public class EventServerTransfer extends BaseEvent {

    /**
     * The target host name or address.
     */
    public final String host;

    /**
     * The target port.
     */
    public final int port;

    /**
     * A read-only snapshot of the query properties sent with the transfer, empty when the server
     * sent none.
     */
    public final Map<String, String> properties;

    /**
     * Stores the transfer target and a copy of its query properties. This does not start or
     * dispatch a transfer.
     *
     * @param host the target host name or address
     * @param port the target port
     * @param properties the query properties sent with the transfer; may be {@code null}
     */
    public EventServerTransfer(String host, int port, Map<String, String> properties) {
        super(JsMacrosClient.clientCore);
        this.host = host;
        this.port = port;
        this.properties = properties == null ? Map.of() : Map.copyOf(properties);
    }

    /**
     * Gets a diagnostic label with the transfer host and port. The host is not escaped, and this
     * is not JSON.
     *
     * @return the event name followed by the host and port
     */
    @Override
    public String toString() {
        return String.format("%s:{\"host\": \"%s\", \"port\": %d}", this.getEventName(), host, port);
    }

}
