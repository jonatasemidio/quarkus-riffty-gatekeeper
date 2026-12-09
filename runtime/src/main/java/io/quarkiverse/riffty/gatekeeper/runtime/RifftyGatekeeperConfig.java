package io.quarkiverse.riffty.gatekeeper.runtime;

import io.quarkus.runtime.annotations.ConfigPhase;
import io.quarkus.runtime.annotations.ConfigRoot;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "quarkus.riffty.gatekeeper")
@ConfigRoot(phase = ConfigPhase.RUN_TIME)
public interface RifftyGatekeeperConfig {

    /**
     * When true (default), enforces fail-closed zero-byte SHA-256 verification on ManualOnly decisions.
     */
    @WithDefault("true")
    boolean failClosed();

    /**
     * Instrumentation scope name emitted on OpenTelemetry spans.
     */
    @WithDefault("io.quarkiverse.riffty.gatekeeper")
    String tracerScope();
}
