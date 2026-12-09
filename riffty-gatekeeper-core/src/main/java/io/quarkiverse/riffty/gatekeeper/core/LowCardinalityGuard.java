package io.quarkiverse.riffty.gatekeeper.core;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Enforces low-cardinality telemetry hygiene (Slide 23):
 * rejects high-cardinality identifiers such as tenant_id, user_id, or request_id
 * from being attached to metrics or telemetry labels.
 */
public final class LowCardinalityGuard {

    private static final Set<String> FORBIDDEN_KEY_FRAGMENTS = Set.of(
            "tenant.id", "tenant_id", "tenantid",
            "user.id", "user_id", "userid",
            "request.id", "request_id", "requestid",
            "session.id", "session_id", "correlation_id"
    );

    private LowCardinalityGuard() {
    }

    public static void assertLowCardinality(Map<String, String> attributes) {
        for (String key : attributes.keySet()) {
            String normalized = key.toLowerCase(Locale.ROOT).trim();
            for (String forbidden : FORBIDDEN_KEY_FRAGMENTS) {
                if (normalized.contains(forbidden)) {
                    throw new HighCardinalityAttributeException(
                            "Forbidden high-cardinality telemetry attribute: '" + key
                                    + "'. Do not emit per-tenant or per-request IDs in metrics.");
                }
            }
        }
    }

    public static final class HighCardinalityAttributeException extends IllegalArgumentException {
        public HighCardinalityAttributeException(String message) {
            super(message);
        }
    }
}
