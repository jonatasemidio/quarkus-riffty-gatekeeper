package io.quarkiverse.riffty.gatekeeper.core;

/**
 * Deterministic Gatekeeper decision for a proposed code transformation.
 */
public record GatekeeperVerdict(
        Decision decision,
        String ruleId,
        String reason,
        String beforeSha256,
        String afterSha256,
        long bytesModified) {

    public enum Decision {
        SAFE,
        MANUAL_ONLY,
        REJECTED
    }

    public boolean fileUnchanged() {
        return beforeSha256.equals(afterSha256) && bytesModified == 0L;
    }
}
