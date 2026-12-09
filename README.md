# Quarkus Riffty Gatekeeper (`quarkus-riffty-gatekeeper`)

Hybrid **agnostic Java 25 core + Quarkus 3.30+ extension** demonstrating Slide 23 of *Quarkus:DEV 2027 — When AI Agents Rewrite Java, Who Controls the Change?*

## Modules

| Module | Artifact ID | Purpose |
| :--- | :--- | :--- |
| **Core** | `io.quarkiverse.riffty:riffty-gatekeeper-core` | Pure Java 25 Gatekeeper verdict model (`SAFE` / `MANUAL_ONLY`), SHA-256 zero-byte-diff file integrity attestation, low-cardinality telemetry guard (blocks `tenant.id` / `user.id` / `request.id`), and OpenTelemetry span instrumentation. |
| **Runtime** | `io.quarkiverse.riffty:quarkus-riffty-gatekeeper` | Quarkus `@ConfigMapping(prefix = "quarkus.riffty.gatekeeper")` and CDI producer wiring `RifftyGatekeeperClient` to Quarkus OpenTelemetry. |
| **Deployment** | `io.quarkiverse.riffty:quarkus-riffty-gatekeeper-deployment` | Build-time feature registration (`riffty-gatekeeper`) and CDI bean registration. |

## Key Engineering Principle (Slide 23)

> **Observability is not proof.** An OpenTelemetry span recording `riffty.decision = MANUAL_ONLY` documents *what the Gatekeeper decided*; SHA-256 attestation and Proof Engine tests verify *what happened to the code and system behavior*. High-cardinality attributes (such as per-tenant identifiers) are explicitly rejected from telemetry metrics.

## Build & Test

```bash
mvn clean verify
```

## Real-World Governance Case Study

- [Enterprise Governance Case Study (`oracle/tribuo` + `quarkiverse/quarkus-langchain4j`)](./docs/CASE_ENTERPRISE_GOVERNANCE.md) — Verified SHA-256 attestations, `MANUAL_ONLY` zero-byte refusal, `SAFE` deterministic hoist, OpenTelemetry span attributes, and `LowCardinalityGuard` enforcement.

## License

Licensed under the [Apache License, Version 2.0](./LICENSE) (see [NOTICE](./NOTICE)).
