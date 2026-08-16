package com.campusos.common.util;

import jakarta.annotation.PostConstruct;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * AES-256-GCM symmetric encryption service.
 *
 * <p>Encrypted format: Base64(IV) + ":" + Base64(ciphertext + auth-tag)
 *
 * <p>The secret key must be a Base64-encoded 32-byte value.
 * Generate one with: {@code openssl rand -base64 32}
 */
@Component
public class AesEncryptionService {

    private static final String ALGORITHM    = "AES/GCM/NoPadding";
    private static final int    GCM_IV_LEN   = 12;   // 96 bits — GCM recommended
    private static final int    GCM_TAG_BITS = 128;

    private final SecureRandom secureRandom = new SecureRandom();
    private final String base64Key;
    private SecretKey secretKey;

    public AesEncryptionService(@Value("${campusos.encryption.secret-key}") String base64Key) {
        this.base64Key = base64Key;
    }

    @PostConstruct
    void initialize() {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        if (keyBytes.length != 32) {
            throw new IllegalStateException(
                    "campusos.encryption.secret-key must decode to exactly 32 bytes for AES-256 (got " + keyBytes.length + ")");
        }
        secretKey = new SecretKeySpec(keyBytes, "AES");
    }

    /** Encrypts {@code plaintext} and returns a storable string. */
    public String encrypt(String plaintext) {
        try {
            byte[] iv = new byte[GCM_IV_LEN];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] cipherBytes = cipher.doFinal(plaintext.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            String encodedIv   = Base64.getEncoder().encodeToString(iv);
            String encodedData = Base64.getEncoder().encodeToString(cipherBytes);
            return encodedIv + ":" + encodedData;
        } catch (Exception ex) {
            throw new IllegalStateException("Encryption failed", ex);
        }
    }

    /** Decrypts a value produced by {@link #encrypt}. */
    public String decrypt(String stored) {
        try {
            String[] parts = stored.split(":", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid encrypted value format");
            }
            byte[] iv          = Base64.getDecoder().decode(parts[0]);
            byte[] cipherBytes = Base64.getDecoder().decode(parts[1]);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_BITS, iv));
            return new String(cipher.doFinal(cipherBytes), java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception ex) {
            throw new IllegalStateException("Decryption failed", ex);
        }
    }
}
