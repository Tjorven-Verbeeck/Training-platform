package ap.periskal.backend.security;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.spec.KeySpec;
import java.util.Base64;

@Component
public class CredentialEncoder {

    @Value("${security.salt}")
    private String salt;

    private static final byte[] IV = new byte[16];

    public String encode(String username, String password) throws Exception {
        System.out.println("username: " + username);
        System.out.println("password: " + password);
        if (username == null || password == null || username.isEmpty() || password.isEmpty()) {
            throw new IllegalArgumentException("Username and password cannot be empty.");
        }

        String combined = username + ":" + password;
        String encrypted = encryptString(combined);
        System.out.println(Base64.getEncoder().encodeToString(encrypted.getBytes(StandardCharsets.UTF_8)));

        return Base64.getEncoder().encodeToString(encrypted.getBytes(StandardCharsets.UTF_8));
    }

    public String[] decode(String encodedString) throws Exception {
        if (encodedString == null || encodedString.isEmpty()) {
            throw new IllegalArgumentException("Encoded string cannot be empty.");
        }

        String base64Decoded = new String(Base64.getDecoder().decode(encodedString), StandardCharsets.UTF_8);
        String decrypted = decryptString(base64Decoded);

        String[] parts = decrypted.split(":");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid encoded string format.");
        }

        return parts;
    }

    private String encryptString(String input) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(deriveKeyFromSalt(), "AES"), new IvParameterSpec(IV));
        byte[] encrypted = cipher.doFinal(input.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encrypted);
    }

    private String decryptString(String input) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(deriveKeyFromSalt(), "AES"), new IvParameterSpec(IV));
        byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(input));
        return new String(decrypted, StandardCharsets.UTF_8);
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
            e.printStackTrace();
            return null;
        }
    }
}
