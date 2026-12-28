package airhacks.zmcp.tools.control;

import airhacks.zmcp.log.control.Log;
import airhacks.zmcp.tools.entity.ToolInstance;
import airhacks.zmcp.tools.entity.ToolSpec;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.ServiceLoader.Provider;
import java.util.function.Function;

public interface ToolLocator {

    static Optional<ToolInstance> findTool(String name) {
        return all().stream()
                .filter(tool -> tool.hasName(name))
                .findFirst();
    }

    @SuppressWarnings("unchecked")
    static List<ToolInstance> all() {
        return ServiceLoader.load(Function.class)
                .stream()
                .map(Provider::get)
                .map(tool -> (Function<Map<String, Object>, Map<String, String>>) tool)
                .map(ToolLocator::toolInstance)
                .flatMap(Optional::stream)
                .toList();
    }

    static Optional<ToolInstance> toolInstance(Function<Map<String, Object>, Map<String, String>> tool) {
        return toolSpec(tool.getClass())
                .map(toolSpec -> ToolInstance.of(tool, toolSpec));
    }

    @SuppressWarnings("unchecked")
    static Optional<ToolSpec> toolSpec(Class<?> toolClass) {
        try {
            var toolSpecField = toolClass.getDeclaredField("TOOL_SPEC");
            toolSpecField.setAccessible(true);
            return switch (toolSpecField.get(null)) {
                case Map<?, ?> toolSpec -> Optional.of(ToolSpec.of((Map<String, String>) toolSpec));
                default -> unexpectedToolSpecType(toolSpecField);
            };
        } catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException _) {
            Log.error("Tool " + toolClass.getName() + " does not have a tool spec");
            return Optional.empty();
        }
    }

    static Optional<ToolSpec> unexpectedToolSpecType(Field toolSpecField) {
        var actualType = toolSpecField.getType().getName();
        Log.error("Expected TOOL_SPEC type is Map<String,String>. Got: " + actualType);
        return Optional.empty();
    }
}
