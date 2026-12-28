
package com.repospec.auth.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class SecretStringCodec {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";

    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;
    private static final int KEY_LENGTH = 32;

    private final SecretKey key;
    private final SecureRandom random = new SecureRandom();

    public SecretStringCodec(
            @Value("${app.security.encryption-key}") String base64Key
    ) {

        if (base64Key == null || base64Key.isBlank()) {
            throw new IllegalArgumentException(
                    "Encryption key is missing"
            );
        }

        byte[] keyBytes;

        try {
            keyBytes = Base64.getDecoder().decode(base64Key);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Encryption key must be valid Base64", e
            );
        }

        if (keyBytes.length != KEY_LENGTH) {
            throw new IllegalArgumentException(
                    "AES key must be 32 bytes"
            );
        }

        this.key = new SecretKeySpec(keyBytes, "AES");
    }

    public String encode(String plainText) throws Exception {

        byte[] iv = new byte[IV_LENGTH];
        random.nextBytes(iv);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);

        GCMParameterSpec parameterSpec =
                new GCMParameterSpec(TAG_LENGTH, iv);

        cipher.init(Cipher.ENCRYPT_MODE, key, parameterSpec);

        byte[] encryptedBytes =
                cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        ByteBuffer buffer = ByteBuffer.allocate(
                iv.length + encryptedBytes.length
        );

        buffer.put(iv);
        buffer.put(encryptedBytes);

        return Base64.getEncoder().encodeToString(buffer.array());
    }

    public String decode(String encryptedText) throws Exception {

        byte[] packed = Base64.getDecoder().decode(encryptedText);

        if (packed.length < IV_LENGTH + 16) {
            throw new IllegalArgumentException(
                    "Invalid encrypted token"
            );
        }

        ByteBuffer buffer = ByteBuffer.wrap(packed);

        byte[] iv = new byte[IV_LENGTH];
        buffer.get(iv);

        byte[] encryptedBytes = new byte[buffer.remaining()];
        buffer.get(encryptedBytes);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);

        GCMParameterSpec parameterSpec =
                new GCMParameterSpec(TAG_LENGTH, iv);

        cipher.init(Cipher.DECRYPT_MODE, key, parameterSpec);

        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }
}
