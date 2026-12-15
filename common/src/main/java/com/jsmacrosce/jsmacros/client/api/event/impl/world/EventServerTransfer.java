package com.jsmacrosce.jsmacros.client.api.event.impl.world;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.JsMacrosClient;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.event.Event;

import java.util.Map;

/**
 * Fires after Minecraft accepts a server transfer and starts connecting to the destination.
 * The previous world may already be closed, and the new login may still be in progress.
 *
 * <pre>
 * JsMacros.on("ServerTransfer", JavaWrapper.methodToJava(function (event) {
 *   Chat.log(`transferring to ${event.host}:${event.port}`);
 * }));
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Network and Chat")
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
     * The destination address's query properties. The map is read-only and empty before
     * Minecraft 26.4 or when the server sent none.
     */
    public final Map<String, String> queryProperties;

    /**
     * Creates a notification for the transfer destination.
     *
     * @param host the target host name or address
     * @param port the target port
     * @param queryProperties the query properties sent with the transfer; may be {@code null}
     */
    public EventServerTransfer(String host, int port, Map<String, String> queryProperties) {
        super(JsMacrosClient.clientCore);
        this.host = host;
        this.port = port;
        this.queryProperties = queryProperties == null ? Map.of() : Map.copyOf(queryProperties);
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
