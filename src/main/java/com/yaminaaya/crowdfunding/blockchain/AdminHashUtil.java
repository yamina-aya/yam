package com.yaminaaya.crowdfunding.blockchain;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import org.web3j.crypto.Hash;

public final class AdminHashUtil {
    private static final int SALT_LENGTH = 32;
    private static final SecureRandom RANDOM = new SecureRandom();

    private AdminHashUtil() {
    }

    public static byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        return salt;
    }

    public static byte[] hashWithSalt(String value, byte[] salt) {
        if (salt == null || salt.length != SALT_LENGTH) {
            throw new IllegalArgumentException("Salt must be 32 bytes.");
        }
        String safeValue = value == null ? "" : value;
        byte[] valueBytes = safeValue.getBytes(StandardCharsets.UTF_8);
        byte[] packed = new byte[valueBytes.length + salt.length];
        System.arraycopy(valueBytes, 0, packed, 0, valueBytes.length);
        System.arraycopy(salt, 0, packed, valueBytes.length, salt.length);
        return Hash.sha3(packed);
    }
}
