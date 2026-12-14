package com.jsmacrosce.jsmacros.core.library.impl;

import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.core.Core;
import com.jsmacrosce.jsmacros.core.library.BaseLibrary;
import com.jsmacrosce.jsmacros.core.library.Library;
import com.jsmacrosce.jsmacros.core.library.impl.classes.HTTPRequest;
import com.jsmacrosce.jsmacros.core.library.impl.classes.HTTPRequest.Response;
import com.jsmacrosce.jsmacros.core.library.impl.classes.Websocket;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Sends HTTP requests and creates WebSocket handlers through the {@code Request} script library.
 * <p>
 * An instance of this class is passed to scripts as the {@code Request} variable.
 * The {@link #get(String)} and {@link #post(String, String)} methods send one-call requests;
 * {@link #create(String)} returns a configurable HTTP request handler, and
 * {@link #createWS(String)} creates a WebSocket handler that connects only when asked.
 * HTTP calls block until a response or connection failure; HTTP error status codes are responses,
 * not connection failures. Response text is cached after its first read.
 * <pre>
 * // the quick form: one call, one response
 * const response = Request.get("https://example.com/api/status");
 * print(`status ${response.responseCode}: ${response.text()}`);
 *
 * // the builder form is for anything the quick form does not cover
 * const request = Request.create("https://example.com/api/echo")
 *   .addHeader("User-Agent", "JsMacrosCE")
 *   .setConnectTimeout(5000)
 *   .setReadTimeout(5000);
 * print(`posted, status ${request.post("hello").responseCode}`);
 *
 * // the quick forms take headers as a java Map rather than as a script object,
 * // so the map has to be built through JavaUtils
 * const headers = JavaUtils.createHashMap();
 * headers.put("Accept", "application/json");
 * print(`with headers, status ${Request.post("https://example.com/api/echo", "hello", headers).responseCode}`);
 *
 * // a websocket installs its handlers by writing to public fields, then connects
 * const socket = Request.createWS("wss://example.com/socket");
 * socket.onTextMessage = JavaWrapper.methodToJava(function (ws, text) {
 *   print(`from the socket: ${text}`);
 * });
 * socket.connect();
 * </pre>
 * @author Wagyourtail
 * @since 1.1.8
 */
@Library("Request")
public class FRequest extends BaseLibrary {

    /**
     * Associates this library with its core; this constructor does not send a request or connect a WebSocket.
     *
     * @param runner the core used by this library
     */
    public FRequest(Core<?, ?> runner) {
        super(runner);
    }

    /**
     * Creates a configurable HTTP request handler for the URL. The request is not sent until a send method is called.
     *
     * @param url the request URL
     * @return a handler for configuring and sending requests to the URL
     * @throws IOException if the URL is malformed
     * @since 1.1.8
     */
    public HTTPRequest create(String url) throws IOException {
        return new HTTPRequest(url);
    }

    /**
     * Sends a GET request without custom headers. The call blocks until a response or connection failure.
     *
     * @param url the request URL
     * @return the response
     * @throws IOException if the connection fails
     * @since 1.1.8
     */
    public Response get(String url) throws IOException {
        return get(url, null);
    }

    /**
     * Sends a blocking GET request. Headers are a Java {@link Map} (build one with
     * {@code JavaUtils.createHashMap()}); the map is copied, and {@code null} sends none. A
     * connection failure throws {@link IOException}; an HTTP error status is still a
     * {@link Response} with a {@code responseCode} to check.
     * <pre>
     * const headers = JavaUtils.createHashMap();
     * headers.put("Accept", "application/json");
     * headers.put("User-Agent", "JsMacrosCE");
     *
     * const response = Request.get("https://example.com/api/status", headers);
     * if (response.responseCode === 200) {
     *   print(response.text());
     * } else {
     *   print(`the server said ${response.responseCode}`);
     * }
     * </pre>
     *
     * @param url     the URL to send the request to
     * @param headers the request headers as a Java Map, or {@code null} for none
     * @return the {@link Response}, including its status code
     * @throws IOException if the connection fails
     * @since 1.1.8
     */
    public Response get(String url, @Nullable Map<String, String> headers) throws IOException {
        HTTPRequest req = new HTTPRequest(url);
        if (headers != null) {
            req.headers = new HashMap<>(headers);
        }
        return req.get();
    }

    /**
     * Sends a POST request without custom headers. The call blocks until a response or connection failure.
     *
     * @param url the request URL
     * @param data the request body
     * @return the response
     * @throws IOException if the connection fails
     * @since 1.1.8
     */
    public Response post(String url, String data) throws IOException {
        return post(url, data, null);
    }

    /**
     * Sends a blocking POST request. Headers are a Java {@link Map}, copied like the GET form;
     * {@code data} is the UTF-8 body, and no {@code Content-Type} is set. Use
     * {@link #create(String)} and its builder when the endpoint needs a content type. A connection
     * failure throws {@link IOException}; an HTTP error status is still a {@link Response}.
     * <pre>
     * const headers = JavaUtils.createHashMap();
     * headers.put("Content-Type", "text/plain");
     * const response = Request.post("https://example.com/api/echo", "hello", headers);
     * print(`status ${response.responseCode}, echoed back as ${response.text()}`);
     * </pre>
     *
     * @param url     the URL to send the request to
     * @param data    the request body
     * @param headers the request headers as a Java Map, or {@code null} for none
     * @return the {@link Response}, including its status code
     * @throws IOException if the connection fails
     * @since 1.1.8
     */
    public Response post(String url, String data, @Nullable Map<String, String> headers) throws IOException {
        HTTPRequest req = new HTTPRequest(url);
        if (headers != null) {
            req.headers = new HashMap<>(headers);
        }
        return req.post(data);
    }

    /**
     * Creates a WebSocket handler without connecting it. Assign its callbacks before the events
     * they handle, because each is read when the event fires.
     * {@link Websocket#connect()} performs the handshake on the calling thread.
     * <pre>
     * const socket = Request.createWS("wss://example.com/socket");
     *
     * // the handlers are public fields, so they are installed by assignment
     * socket.onTextMessage = JavaWrapper.methodToJava(function (ws, text) {
     *   print(`received: ${text}`);
     *   ws.sendText(`echo: ${text}`);
     * });
     * socket.onError = JavaWrapper.methodToJava(function (ws, error) {
     *   print(`the socket failed: ${error}`);
     * });
     *
     * socket.connect();
     * // later
     * socket.close();
     * </pre>
     *
     * @param url the websocket address to open
     * @return a handler that has not yet connected
     * @throws IOException if the address cannot be parsed as a URL
     * @since 1.2.7
     */
    public Websocket createWS(String url) throws IOException {
        return new Websocket(url);
    }

    /**
     * Creates a WebSocket handler without connecting it. Use {@link #createWS(String)} instead.
     *
     * @param url the websocket address to open
     * @return a handler that is not yet connected
     * @throws IOException if the address cannot be parsed as a URL
     * @since 1.1.9
     * @deprecated 1.2.7
     */
    @DocletIgnore
    @Deprecated
    public Websocket createWS2(String url) throws IOException {
        return new Websocket(url);
    }

}
