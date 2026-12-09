package io.quarkiverse.riffty.gatekeeper.core;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

/**
 * Evaluates proposed transformations through a deterministic policy boundary,
 * verifies SHA-256 file integrity on fail-closed ManualOnly decisions, and records
 * low-cardinality OpenTelemetry spans for observability (distinct from proof).
 */
public final class RifftyGatekeeperClient {

    @FunctionalInterface
    public interface PolicyEvaluator {
        DecisionOutcome evaluate(Path targetFile) throws IOException;
    }

    public record DecisionOutcome(
            GatekeeperVerdict.Decision decision,
            String ruleId,
            String reason,
            long bytesModified) {
    }

    private final Tracer tracer;
    private final boolean failClosed;

    public RifftyGatekeeperClient(Tracer tracer, boolean failClosed) {
        this.tracer = (tracer != null) ? tracer : GlobalOpenTelemetry.getTracer("io.quarkiverse.riffty.gatekeeper");
        this.failClosed = failClosed;
    }

    public GatekeeperVerdict evaluate(
            Path targetFile,
            PolicyEvaluator evaluator,
            Map<String, String> extraLowCardinalityAttrs) throws IOException {
        Objects.requireNonNull(targetFile, "targetFile");
        Objects.requireNonNull(evaluator, "evaluator");
        if (extraLowCardinalityAttrs != null && !extraLowCardinalityAttrs.isEmpty()) {
            LowCardinalityGuard.assertLowCardinality(extraLowCardinalityAttrs);
        }

        String beforeHash = FileIntegrityAttestor.sha256Hex(targetFile);

        Span span = tracer.spanBuilder("riffty.gatekeeper.evaluate").startSpan();
        try (Scope ignored = span.makeCurrent()) {
            DecisionOutcome outcome = evaluator.evaluate(targetFile);
            String afterHash = FileIntegrityAttestor.sha256Hex(targetFile);

            if (failClosed
                    && outcome.decision() == GatekeeperVerdict.Decision.MANUAL_ONLY
                    && !beforeHash.equals(afterHash)) {
                throw new IllegalStateException(
                        "Fail-closed invariant violated: file hash changed during MANUAL_ONLY evaluation for "
                                + targetFile.getFileName());
            }

            GatekeeperVerdict verdict = new GatekeeperVerdict(
                    outcome.decision(),
                    outcome.ruleId(),
                    outcome.reason(),
                    beforeHash,
                    afterHash,
                    outcome.bytesModified());

            span.setAttribute("riffty.rule.id", verdict.ruleId());
            span.setAttribute("riffty.decision", verdict.decision().name());
            span.setAttribute("riffty.bytes_modified", verdict.bytesModified());
            span.setAttribute("riffty.hash_unchanged", verdict.fileUnchanged());
            if (extraLowCardinalityAttrs != null) {
                extraLowCardinalityAttrs.forEach(span::setAttribute);
            }
            return verdict;
        } finally {
            span.end();
        }
    }
}
