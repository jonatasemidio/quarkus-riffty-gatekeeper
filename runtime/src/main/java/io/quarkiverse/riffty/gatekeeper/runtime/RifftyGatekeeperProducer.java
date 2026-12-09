package io.quarkiverse.riffty.gatekeeper.runtime;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Tracer;
import io.quarkiverse.riffty.gatekeeper.core.RifftyGatekeeperClient;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;

@ApplicationScoped
public class RifftyGatekeeperProducer {

    @Inject
    RifftyGatekeeperConfig config;

    @Inject
    Instance<Tracer> tracerInstance;

    @Produces
    @ApplicationScoped
    public RifftyGatekeeperClient rifftyGatekeeperClient() {
        Tracer tracer = tracerInstance.isResolvable()
                ? tracerInstance.get()
                : GlobalOpenTelemetry.getTracer(config.tracerScope());
        return new RifftyGatekeeperClient(tracer, config.failClosed());
    }
}
