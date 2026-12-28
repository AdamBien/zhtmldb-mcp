package airhacks.zmcp.prompts.control;

import airhacks.zmcp.prompts.entity.PromptInstance;
import airhacks.zmcp.prompts.entity.PromptSignature;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/// Supplies the prompts offered to the client. It is asked with every request, so prompts can change
/// while the server is running.
public interface PromptSource {

    List<PromptSignature> all();

    /// Returns the prompt with the arguments the client has sent, or nothing if no prompt has the name.
    /// The message of an `IllegalArgumentException` tells the client why a request is rejected.
    Optional<PromptInstance> get(String name, Map<String, String> arguments);
}
