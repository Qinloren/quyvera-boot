package com.zeeyeh.quyvera.plugin.pkg.model;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author Qinloren
 * @date 2026/12/30 15:02
 */
public final class QypEncryptedPayload {

    private final byte[] ciphertext;

    private final byte[] nonce;

    public QypEncryptedPayload(byte[] ciphertext, byte[] nonce) {
        this.ciphertext = Objects.requireNonNull(ciphertext).clone();
        this.nonce = Objects.requireNonNull(nonce).clone();
    }

    public byte[] getCiphertext() {
        return ciphertext.clone();
    }

    public byte[] getNonce() {
        return nonce.clone();
    }

    public int getSize() {
        return ciphertext.length;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof QypEncryptedPayload other)) {
            return false;
        }
        return Arrays.equals(ciphertext, other.ciphertext)
                && Arrays.equals(nonce, other.nonce);
    }

    @Override
    public int hashCode() {
        int result = Arrays.hashCode(ciphertext);
        return 31 * result + Arrays.hashCode(nonce);
    }
}