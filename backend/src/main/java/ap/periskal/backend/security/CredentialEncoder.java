package ap.periskal.backend.security;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.security.spec.KeySpec;
import java.util.Base64;

import ap.periskal.backend.exception.security.EncryptionException;

@Slf4j
@Component
public class CredentialEncoder {

    @Value("${security.salt}")
    private String salt;

    private static final byte[] IV = new byte[16];

    public String encode(String username, String password) {
        log.debug("Starting encryption for credentials");
        if (username == null || password == null || username.isEmpty() || password.isEmpty()) {
            log.error("Empty username or password provided for encryption");
            throw new IllegalArgumentException("Username and password cannot be empty.");
        }
        String combined = username + ":" + password;
        String encrypted = encryptString(combined);
        return Base64.getEncoder().encodeToString(encrypted.getBytes(StandardCharsets.UTF_8));
    }

    private String encryptString(String input) {
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(deriveKeyFromSalt(), "AES"), new IvParameterSpec(IV));
            byte[] encrypted = cipher.doFinal(input.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            log.error("Encryption failed", e);
            throw new EncryptionException("Failed to encrypt credentials", e);
        }
    }

    private byte[] deriveKeyFromSalt() {
        try {
            byte[] saltBytes = salt.getBytes(StandardCharsets.UTF_8);
            int iterations = 10000;
            int keyLength = 256;

            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            KeySpec spec = new PBEKeySpec(salt.toCharArray(), saltBytes, iterations, keyLength);
            return factory.generateSecret(spec).getEncoded();
        } catch (Exception e) {
            log.error("Error deriving key from salt", e);
            return new byte[0];
        }
    }
}
