package net.celloscope.aes.crypto;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import net.celloscope.aes.config.AesCryptoProperties;
import net.celloscope.aes.exception.CryptoOperationException;
import net.celloscope.aes.exception.InvalidCryptoInputException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class AesGcmCryptoProvider implements CryptoProvider {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String KEY_ALGORITHM = "AES";
    private static final Base64.Encoder BASE64_ENCODER = Base64.getEncoder();
    private static final Base64.Decoder BASE64_DECODER = Base64.getDecoder();

    private final AesCryptoProperties properties;
    private final SecureRandom secureRandom;

    @Autowired
    public AesGcmCryptoProvider(AesCryptoProperties properties, SecureRandom secureRandom) {
        this.properties = properties;
        this.secureRandom = secureRandom;
    }

    @Override
    public String algorithm() {
        return TRANSFORMATION;
    }

    @Override
    public CryptoResult encrypt(String plainText, String secretKey, String iv) {
        byte[] nonce = resolveNonce(iv);

        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, buildSecretKey(secretKey), gcmSpec(nonce));
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            return new CryptoResult(
                    encodeBase64(encryptedBytes),
                    algorithm(),
                    encodeBase64(nonce),
                    properties.tagLengthBits()
            );
        } catch (GeneralSecurityException exception) {
            throw new CryptoOperationException("AES-GCM encryption failed", exception);
        }
    }

    @Override
    public CryptoResult decrypt(String cipherText, String secretKey, String iv) {
        if (!StringUtils.hasText(iv)) {
            throw new InvalidCryptoInputException("iv is required for AES-GCM decryption");
        }

        byte[] nonce = decodeBase64(iv, "iv");
        validateNonce(nonce);

        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, buildSecretKey(secretKey), gcmSpec(nonce));
            byte[] plainBytes = cipher.doFinal(decodeBase64(cipherText, "data"));

            return new CryptoResult(
                    new String(plainBytes, StandardCharsets.UTF_8),
                    algorithm(),
                    encodeBase64(nonce),
                    properties.tagLengthBits()
            );
        } catch (AEADBadTagException exception) {
            throw new InvalidCryptoInputException("Unable to decrypt data. Verify ciphertext, iv, and secretKey.", exception);
        } catch (GeneralSecurityException exception) {
            throw new CryptoOperationException("AES-GCM decryption failed", exception);
        }
    }

    private SecretKeySpec buildSecretKey(String secretKey) {
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        int keyLength = keyBytes.length;

        if (keyLength != 16 && keyLength != 24 && keyLength != 32) {
            throw new InvalidCryptoInputException("secretKey must be 16, 24, or 32 UTF-8 bytes for AES");
        }

        return new SecretKeySpec(keyBytes, KEY_ALGORITHM);
    }

    private byte[] resolveNonce(String iv) {
        if (StringUtils.hasText(iv)) {
            byte[] providedNonce = decodeBase64(iv, "iv");
            validateNonce(providedNonce);
            return providedNonce;
        }

        byte[] generatedNonce = new byte[properties.nonceLengthBytes()];
        secureRandom.nextBytes(generatedNonce);
        return generatedNonce;
    }

    private GCMParameterSpec gcmSpec(byte[] nonce) {
        return new GCMParameterSpec(properties.tagLengthBits(), nonce);
    }

    private void validateNonce(byte[] nonce) {
        if (nonce.length != properties.nonceLengthBytes()) {
            throw new InvalidCryptoInputException("iv must decode to a 12-byte AES-GCM nonce");
        }
    }

    private String encodeBase64(byte[] value) {
        return BASE64_ENCODER.encodeToString(value);
    }

    private byte[] decodeBase64(String value, String fieldName) {
        try {
            return BASE64_DECODER.decode(value);
        } catch (IllegalArgumentException exception) {
            throw new InvalidCryptoInputException(fieldName + " must be valid Base64", exception);
        }
    }
}
