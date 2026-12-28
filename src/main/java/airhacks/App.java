package airhacks;

import airhacks.zhtmldbmcp.configuration.control.Configuration;
import airhacks.zhtmldbmcp.configuration.control.ZCfg;
import airhacks.zmcp.lifecycle.boundary.LifecycleSTDIOProtocol;
import airhacks.zmcp.router.boundary.FrontDoor;
import airhacks.zmcp.tools.boundary.ToolsSTDIOProtocol;
import java.io.IOException;
import java.util.List;

public interface App {

    /// Without a name, agents share the datastore of the zhtmldb command itself.
    String DEFAULT_NAME = "zhtmldb";

    static void main(String... args) throws IOException {
        var name = args.length == 0 ? DEFAULT_NAME : args[0];
        try {
            ZCfg.load(name);
            Configuration.datastore();
        } catch (IllegalStateException notConfigured) {
            System.err.println(notConfigured.getMessage());
            System.exit(1);
        }
        airhacks.zmcp.configuration.control.ZCfg.load(name);
        var tools = new ToolsSTDIOProtocol();
        var lifecycle = new LifecycleSTDIOProtocol(List.of(tools));
        new FrontDoor(List.of(tools, lifecycle)).start();
    }
}
