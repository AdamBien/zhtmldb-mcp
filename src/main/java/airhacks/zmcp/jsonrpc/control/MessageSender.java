package airhacks.zmcp.jsonrpc.control;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

import org.json.JSONObject;

/// Sends one message per line to stdout.
public class MessageSender {
    PrintWriter writer;

    public MessageSender() {
        this.writer = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
    }

    public void send(JSONObject message) {
        writer.println(message);
    }
}
