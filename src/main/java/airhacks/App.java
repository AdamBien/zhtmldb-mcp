package airhacks;

import airhacks.zhtmldbmcp.configuration.control.Configuration;
import airhacks.zhtmldbmcp.configuration.control.ZCfg;
import airhacks.zhtmldbmcp.prompts.boundary.Prompts;
import airhacks.zhtmldbmcp.prompts.entity.Prompt;
import airhacks.zmcp.lifecycle.boundary.LifecycleSTDIOProtocol;
import airhacks.zmcp.prompts.boundary.PromptsSTDIOProtocol;
import airhacks.zmcp.prompts.control.PromptSource;
import airhacks.zmcp.prompts.entity.Message;
import airhacks.zmcp.prompts.entity.PromptArgument;
import airhacks.zmcp.prompts.entity.PromptInstance;
import airhacks.zmcp.prompts.entity.PromptSignature;
import airhacks.zmcp.router.boundary.FrontDoor;
import airhacks.zmcp.router.boundary.HttpFrontDoor;
import airhacks.zmcp.router.control.RequestHandler;
import airhacks.zmcp.tools.boundary.ToolsSTDIOProtocol;
import java.io.IOException;
import java.net.BindException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public interface App {

    String DEFAULT_NAME = "zhtmldb-mcp";
    String HTTP = "-http";

    static void main(String... args) throws IOException {
        var http = List.of(args).contains(HTTP);
        var name = Stream.of(args)
                .filter(argument -> !HTTP.equals(argument))
                .findFirst()
                .orElse(DEFAULT_NAME);
        try {
            ZCfg.load(name);
            Configuration.datastore();
        } catch (IllegalStateException notConfigured) {
            System.err.println(notConfigured.getMessage());
            System.exit(1);
        }
        airhacks.zmcp.configuration.control.ZCfg.load(name);
        var tools = new ToolsSTDIOProtocol();
        var prompts = new PromptsSTDIOProtocol(new DatastorePrompts());
        var lifecycle = new LifecycleSTDIOProtocol(List.of(tools, prompts));
        var requestHandlers = List.of(tools, prompts, lifecycle);
        if (http) {
            startHttp(name, requestHandlers);
        } else {
            new FrontDoor(requestHandlers).start();
        }
    }

    static void startHttp(String name, List<RequestHandler> requestHandlers) throws IOException {
        var port = airhacks.zmcp.configuration.control.Configuration.httpPort();
        try {
            new HttpFrontDoor(requestHandlers, port).start();
            IO.println("%s listens on http://localhost:%d/mcp, the records are in %s".formatted(name, port, Configuration.datastore()));
        } catch (BindException e) {
            System.err.println("cannot listen on port %d, set http.port to use another one: %s".formatted(port, e.getMessage()));
            System.exit(1);
        }
    }

    /// Hands the prompts of the datastore to zmcp, so neither has to know the other.
    record DatastorePrompts() implements PromptSource {

        static final String TEXT = "text";

        @Override
        public List<PromptSignature> all() {
            return Prompts.listPrompts().stream().map(DatastorePrompts::signature).toList();
        }

        @Override
        public Optional<PromptInstance> get(String name, Map<String, String> arguments) {
            var picked = Prompts.pickPrompt(name, arguments.getOrDefault(TEXT, ""));
            var prompt = picked.prompt();
            return Optional.of(new PromptInstance(signature(prompt), prompt.description(), Message.text(picked.request())));
        }

        static PromptSignature signature(Prompt prompt) {
            var text = new PromptArgument(TEXT, prompt.optionalText(), false);
            return new PromptSignature(prompt.name(), prompt.description(), List.of(text));
        }
    }
}
