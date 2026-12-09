package io.quarkiverse.riffty.gatekeeper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.opentelemetry.api.trace.TracerProvider;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RifftyGatekeeperCoreTest {

    @TempDir
    Path tempDir;

    @Test
    void manualOnlyRefusalPreservesSha256ZeroBytesWritten() throws Exception {
        Path file = tempDir.resolve("OCIUtil.java");
        Files.writeString(file, "ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);");

        RifftyGatekeeperClient client = new RifftyGatekeeperClient(
                TracerProvider.noop().get("test"), true);

        GatekeeperVerdict verdict = client.evaluate(
                file,
                target -> new RifftyGatekeeperClient.DecisionOutcome(
                        GatekeeperVerdict.Decision.MANUAL_ONLY,
                        "JAVA-OBJMAP-001",
                        "ObjectMapper mutates configuration and escapes method scope",
                        0L),
                Map.of("riffty.tier", "tier2_semantic"));

        assertEquals(GatekeeperVerdict.Decision.MANUAL_ONLY, verdict.decision());
        assertTrue(verdict.fileUnchanged());
        assertEquals(verdict.beforeSha256(), verdict.afterSha256());
        assertEquals(0L, verdict.bytesModified());
    }

    @Test
    void rejectsHighCardinalityTenantIdTelemetryAttribute() throws Exception {
        Path file = tempDir.resolve("InvoiceCodec.java");
        Files.writeString(file, "import com.fasterxml.jackson.databind.ObjectMapper;");

        RifftyGatekeeperClient client = new RifftyGatekeeperClient(
                TracerProvider.noop().get("test"), true);

        assertThrows(
                LowCardinalityGuard.HighCardinalityAttributeException.class,
                () -> client.evaluate(
                        file,
                        target -> new RifftyGatekeeperClient.DecisionOutcome(
                                GatekeeperVerdict.Decision.SAFE,
                                "JAVA-JACKSON3-DATABIND-IMPORT-001",
                                "Safe databind import migration",
                                42L),
                        Map.of("tenant.id", "tenant-12345")));
    }

    @Test
    void failClosedDetectsUnauthorizedWriteDuringManualOnly() throws Exception {
        Path file = tempDir.resolve("MutatedFile.java");
        Files.writeString(file, "original");

        RifftyGatekeeperClient client = new RifftyGatekeeperClient(
                TracerProvider.noop().get("test"), true);

        assertThrows(
                IllegalStateException.class,
                () -> client.evaluate(
                        file,
                        target -> {
                            // Simulates a buggy tool writing despite returning MANUAL_ONLY
                            Files.writeString(target, "tampered");
                            return new RifftyGatekeeperClient.DecisionOutcome(
                                    GatekeeperVerdict.Decision.MANUAL_ONLY,
                                    "JAVA-OBJMAP-001",
                                    "Should not have written",
                                    8L);
                        },
                        Map.of()));
    }
}
