package io.quarkiverse.riffty.gatekeeper.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Computes SHA-256 digests before and after Gatekeeper evaluation to prove
 * fail-closed ManualOnly decisions write zero bytes.
 */
public final class FileIntegrityAttestor {

    private FileIntegrityAttestor() {
    }

    public static String sha256Hex(Path path) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = Files.readAllBytes(path);
            return HexFormat.of().formatHex(md.digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }
}
