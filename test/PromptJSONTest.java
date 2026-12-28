import airhacks.zmcp.prompts.entity.Message;
import airhacks.zmcp.prompts.entity.PromptArgument;
import airhacks.zmcp.prompts.entity.PromptInstance;
import airhacks.zmcp.prompts.entity.PromptResponses;
import airhacks.zmcp.prompts.entity.PromptSignature;

PromptArgument code = new PromptArgument("code", "The code to review", true);
PromptSignature codeReview = new PromptSignature("code_review",
        "Asks the LLM to analyze code quality and suggest improvements", List.of(code));
Message helloWorld = new Message("user", "text", "Hello, world!");

void main() throws IOException {
    JSONAssertions.assertEquals(helloWorld.toJson(), load("hello_world_message"));

    JSONAssertions.assertEquals(code.toJson(), """
            {
                "name": "code",
                "description": "The code to review",
                "required": true
            }""");

    JSONAssertions.assertEquals(codeReview.toJson(), """
            {
                "name": "code_review",
                "description": "Asks the LLM to analyze code quality and suggest improvements",
                "arguments": [
                    {"name": "code", "description": "The code to review", "required": true}
                ]
            }""");

    JSONAssertions.assertEquals(PromptResponses.listPrompts(1, List.of(codeReview)), load("listing_prompts_response"));

    var prompt = new PromptInstance(codeReview, "Code review prompt", helloWorld);
    JSONAssertions.assertEquals(PromptResponses.getPrompt(1, prompt), load("get_prompt_response"));

    promptIsReadFromJSON();
}

void promptIsReadFromJSON() throws IOException {
    var prompt = PromptInstance.fromJson(load("hello_world_prompt"));
    assert "Hello world prompt".equals(prompt.description()) : "unexpected description: " + prompt.description();
    assert helloWorld.equals(prompt.message()) : "expected %s but got %s".formatted(helloWorld, prompt.message());
}

String load(String file) throws IOException {
    return Files.readString(Path.of("test/json/promptresponses", file + ".json"));
}
