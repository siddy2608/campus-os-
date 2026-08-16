package com.campusos.auth.service;

import com.campusos.auth.dto.TwoFactorSetupResponse;
import com.campusos.auth.entity.User;
import com.campusos.auth.repository.UserRepository;
import com.campusos.common.exception.ApiException;
import com.campusos.common.util.AesEncryptionService;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * TOTP-based two-factor authentication service.
 *
 * <p>The TOTP shared secret is encrypted with AES-256-GCM before being stored in
 * the database, so a DB breach does not expose raw secrets.
 */
@Service
@RequiredArgsConstructor
public class TwoFactorService {

    private final SecureRandom secureRandom = new SecureRandom();
    private final UserRepository userRepository;
    private final AesEncryptionService aesEncryptionService;

    @Transactional
    public TwoFactorSetupResponse enable(User user) {
        byte[] secretBytes = new byte[20];
        secureRandom.nextBytes(secretBytes);
        String rawSecret = Base64.getUrlEncoder().withoutPadding().encodeToString(secretBytes);

        // Encrypt before persisting
        user.setTwoFactorSecretEncrypted(aesEncryptionService.encrypt(rawSecret));
        user.setTwoFactorEnabled(true);
        userRepository.save(user);

        String label = URLEncoder.encode("CampusOS:" + user.getEmail(), StandardCharsets.UTF_8);
        String otpAuthUri = "otpauth://totp/" + label + "?secret=" + rawSecret + "&issuer=CampusOS";
        return new TwoFactorSetupResponse(rawSecret, otpAuthUri, true);
    }

    @Transactional
    public void disable(User user) {
        user.setTwoFactorEnabled(false);
        user.setTwoFactorSecretEncrypted(null);
        userRepository.save(user);
    }

    public boolean verify(User user, String code) {
        if (!user.isTwoFactorEnabled()) {
            return true;
        }
        String encryptedSecret = user.getTwoFactorSecretEncrypted();
        if (encryptedSecret == null) {
            return false;
        }
        // Decrypt before use; the raw secret never rests in plaintext in the DB
        String rawSecret = aesEncryptionService.decrypt(encryptedSecret);
        return code != null
                && (code.equals(totp(rawSecret, 0))
                ||  code.equals(totp(rawSecret, -1))
                ||  code.equals(totp(rawSecret, 1)));
    }

    private String totp(String secret, int offset) {
        try {
            byte[] key = Base64.getUrlDecoder().decode(secret);
            long counter = (Instant.now().getEpochSecond() / 30L) + offset;
            byte[] data = ByteBuffer.allocate(8).putLong(counter).array();
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] hash = mac.doFinal(data);
            int index  = hash[hash.length - 1] & 0x0f;
            int binary = ((hash[index]     & 0x7f) << 24)
                       | ((hash[index + 1] & 0xff) << 16)
                       | ((hash[index + 2] & 0xff) <<  8)
                       |  (hash[index + 3] & 0xff);
            return String.format("%06d", binary % 1_000_000);
        } catch (Exception ex) {
            throw new ApiException("Unable to verify 2FA code");
        }
    }
}
