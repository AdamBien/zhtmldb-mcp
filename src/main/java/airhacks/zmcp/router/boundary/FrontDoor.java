package airhacks.zmcp.router.boundary;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

import airhacks.zmcp.jsonrpc.control.MessageSender;
import airhacks.zmcp.log.control.Log;
import airhacks.zmcp.router.control.Dispatcher;
import airhacks.zmcp.router.control.RequestHandler;

public class FrontDoor {

    Dispatcher dispatcher;
    MessageSender messageSender;

    public FrontDoor(List<RequestHandler> requestHandlers) {
        this.dispatcher = new Dispatcher(requestHandlers);
        this.messageSender = new MessageSender();
    }

    public void start() throws IOException {
        Log.info("Starting StdioTransport");
        try (var isr = new InputStreamReader(System.in); var reader = new BufferedReader(isr)) {
            while (true) {
                try {
                    Log.info("Waiting for next message...");
                    var line = reader.readLine();
                    if (line == null) {
                        Log.info("Connection closed by client ");
                        break;
                    }
                    if (line.isBlank()) {
                        Log.info("Received blank line, skipping");
                        continue;
                    }
                    this.dispatcher.dispatch(line).ifPresent(this.messageSender::send);
                } catch (IOException e) {
                    Log.error("Error reading from input: " + e);
                    break;
                }
            }
        } finally {
            Log.info("StdioTransport stopped");
        }
    }
}
