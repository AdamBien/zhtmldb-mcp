package airhacks.zmcp.router.boundary;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.json.JSONObject;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import airhacks.zmcp.log.control.Log;
import airhacks.zmcp.router.control.Dispatcher;
import airhacks.zmcp.router.control.RequestHandler;
import airhacks.zmcp.router.control.RequestSummary;

/// Answers one request at a time, so the request handlers do not have to be thread-safe.
///
/// https://modelcontextprotocol.io/specification/2025-06-18/basic/transports#streamable-http
public class HttpFrontDoor {

    static final String PATH = "/mcp";
    static final int OK = 200;
    static final int ACCEPTED = 202;
    static final int BAD_REQUEST = 400;
    static final int FORBIDDEN = 403;
    static final int METHOD_NOT_ALLOWED = 405;
    static final int NO_BODY = -1;
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    Dispatcher dispatcher;
    int port;

    public HttpFrontDoor(List<RequestHandler> requestHandlers, int port) {
        this.dispatcher = new Dispatcher(requestHandlers);
        this.port = port;
    }

    /// Returns once the server listens on all network interfaces; it runs until it is stopped.
    public HttpServer start() throws IOException {
        var server = HttpServer.create(new InetSocketAddress(this.port), 0);
        server.createContext(PATH, this::answer);
        server.start();
        Log.info("HTTP transport started on port " + server.getAddress().getPort());
        return server;
    }

    void answer(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (isSentByWebPage(exchange)) {
                Log.error("Rejected request of a web page: " + exchange.getRequestHeaders().getFirst("Origin"));
                exchange.sendResponseHeaders(FORBIDDEN, NO_BODY);
                return;
            }
            if (!"POST".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "POST");
                exchange.sendResponseHeaders(METHOD_NOT_ALLOWED, NO_BODY);
                return;
            }
            var message = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            var start = System.nanoTime();
            var response = this.dispatcher.dispatch(message);
            var duration = Duration.ofNanos(System.nanoTime() - start);
            Log.http("%s %s %s".formatted(
                    LocalTime.now().format(TIME),
                    exchange.getRemoteAddress().getAddress().getHostAddress(),
                    RequestSummary.of(message, response, duration)));
            if (response.isEmpty()) {
                exchange.sendResponseHeaders(ACCEPTED, NO_BODY);
                return;
            }
            send(exchange, response.get());
        }
    }

    /// Browsers add the header to every POST, MCP clients do not send it.
    static boolean isSentByWebPage(HttpExchange exchange) {
        return exchange.getRequestHeaders().containsKey("Origin");
    }

    static void send(HttpExchange exchange, JSONObject response) throws IOException {
        var body = response.toString().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status(response), body.length);
        exchange.getResponseBody().write(body);
    }

    /// Only a message that is not a valid request is answered without an id.
    static int status(JSONObject response) {
        return response.isNull("id") ? BAD_REQUEST : OK;
    }
}
