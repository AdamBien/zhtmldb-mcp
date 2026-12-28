import airhacks.zmcp.configuration.control.ZCfg;
import airhacks.zmcp.prompts.control.PromptLoader;
import airhacks.zmcp.prompts.entity.PromptInstance;
import airhacks.zmcp.prompts.entity.PromptSignature;

void main() {
    ZCfg.load("zmcp-test");
    var loader = new PromptLoader(Path.of("test/json/prompts"));

    var names = loader.all().stream().map(PromptSignature::name).sorted().toList();
    assert names.equals(List.of("duke", "hello")) : "expected duke and hello but got " + names;

    var duke = loader.get("duke", Map.of()).map(PromptInstance::name);
    assert duke.equals(Optional.of("duke")) : "expected duke but got " + duke;

    var unknown = loader.get("unknown", Map.of());
    assert unknown.isEmpty() : "expected no prompt but got " + unknown;
}
