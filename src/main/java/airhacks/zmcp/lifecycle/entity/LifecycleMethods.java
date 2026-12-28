package airhacks.zmcp.lifecycle.entity;

import airhacks.zmcp.router.entity.RequestMethods;
import java.util.Optional;

public enum LifecycleMethods implements RequestMethods {
    INITIALIZE("initialize"),
    PING("ping");

    private final String method;

    LifecycleMethods(String method) {
        this.method = method;
    }

    public static Optional<LifecycleMethods> fromString(String method) {
        for (LifecycleMethods protocol : values()) {
            if (protocol.method.equals(method)) {
                return Optional.of(protocol);
            }
        }
        return Optional.empty();
    }
    public String method() {
        return method;
    }
}
