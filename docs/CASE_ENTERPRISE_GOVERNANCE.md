# Enterprise Governance Case Study — Dual-Repo Verification (`oracle/tribuo` + `quarkiverse/quarkus-langchain4j`)

This case study documents an end-to-end, real-world governance run pairing **`io.quarkiverse.riffty:riffty-gatekeeper-core:0.1.0-SNAPSHOT`** with the **`riffty 0.4.1`** Tier 2 semantic Java engine (`jdk 25 (javac + error-prone + picnic · stdio)`) against two unmodified upstream GitHub repositories.

## Objective

Prove Slide 23's core invariant (**Observability is not proof**) on real production Java code:

1. **Fail-Closed Zero-Byte Refusal (`MANUAL_ONLY`)**: When `riffty` detects a mutating/escaping `new ObjectMapper()` in `oracle/tribuo`, `RifftyGatekeeperClient` enforces `beforeSha256 == afterSha256`, `bytesModified == 0`, and `fileUnchanged() == true`.
2. **Deterministic Safe Remediation (`SAFE`)**: When `riffty` proves a stateless local `new ObjectMapper()` in `quarkiverse/quarkus-langchain4j`, `RifftyGatekeeperClient` attests the deterministic `private static final ObjectMapper OBJECT_MAPPER` hoist and exact SHA-256 transition.
3. **Low-Cardinality Telemetry Enforcement (`LowCardinalityGuard`)**: Passing `tenant.id` into `RifftyGatekeeperClient.evaluate(...)` throws `HighCardinalityAttributeException` before any OpenTelemetry span is started.

## Verified Results (Pinned Upstream SHAs)

| Upstream Repository | Pinned Commit SHA | Target File | Verdict | Rule ID | Before SHA-256 | After SHA-256 | Bytes Modified | `fileUnchanged()` |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | ---: | :--- |
| **`oracle/tribuo`** | `820026e6f843819c771c943b42f5cd22d58d0b00` | `Interop/OCI/src/main/java/org/tribuo/interop/oci/OCIUtil.java` | **`MANUAL_ONLY`** | `JAVA-OBJMAP-001` | `63d7225d27efbbe892cae2685a258599bdefcf34ff0ddfcc911c7c0db17219ff` | `63d7225d27efbbe892cae2685a258599bdefcf34ff0ddfcc911c7c0db17219ff` | `0` | `true` |
| **`quarkiverse/quarkus-langchain4j`** | `9e490f22766c97e89be68dc354b22d8eab630aa1` | `core/deployment/src/main/java/io/quarkiverse/langchain4j/deployment/devui/OpenWebUIDevUIProcessor.java` | **`SAFE`** | `JAVA-OBJMAP-001` | `25784fad00519364396fe0826e0b62abe61122f3ecf30e87f121f974248ee721` | `dfa7fa8e7e071e42922d2dd9680327028935b15f3dcd1b207a44fed598196209` | `70` | `false` |

## Recorded OpenTelemetry Span Attributes

Each accepted `RifftyGatekeeperClient.evaluate(...)` call emits a single low-cardinality `riffty.gatekeeper.evaluate` span:

- **`oracle/tribuo` (`OCIUtil.java`)**:
  - `riffty.rule.id = JAVA-OBJMAP-001`
  - `riffty.decision = MANUAL_ONLY`
  - `riffty.bytes_modified = 0`
  - `riffty.hash_unchanged = true`
  - `riffty.repo = oracle/tribuo`
  - `riffty.tier = tier2_semantic`
- **`quarkiverse/quarkus-langchain4j` (`OpenWebUIDevUIProcessor.java`)**:
  - `riffty.rule.id = JAVA-OBJMAP-001`
  - `riffty.decision = SAFE`
  - `riffty.bytes_modified = 70`
  - `riffty.hash_unchanged = false`
  - `riffty.repo = quarkiverse/quarkus-langchain4j`
  - `riffty.tier = tier2_semantic`

## Cardinality Guard Verification

Supplying `Map.of("tenant.id", "tenant-acme-99182")` to `RifftyGatekeeperClient.evaluate(...)` raises:

```text
HighCardinalityAttributeException: Forbidden high-cardinality telemetry attribute: 'tenant.id'. Do not emit per-tenant or per-request IDs in metrics.
```

Zero spans are created and the policy evaluator is never invoked.

## Reproducibility

The complete 4-step Anti-Potemkin benchmark harness (`reproduce.sh`, `tests/GatekeeperGovernanceHarness.java`, execution logs, and git diff patches) is published in the companion `riffty-assets` benchmark suite under:

- `benchmarks/quarkus_dev_2027_talk2/case-08-quarkus-gatekeeper-otel-governance/`
