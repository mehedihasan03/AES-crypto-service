package net.celloscope.aes.crypto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import net.celloscope.aes.config.AesCryptoProperties;
import net.celloscope.aes.exception.InvalidCryptoInputException;
import org.junit.jupiter.api.Test;

class AesGcmCryptoProviderTest {

    private static final String AES_256_KEY = "0123456789abcdef0123456789abcdef";

    private final AesGcmCryptoProvider provider = new AesGcmCryptoProvider(
            new AesCryptoProperties(12, 128),
            new SecureRandom()
    );

    @Test
    void encryptAndDecryptRoundTripWithGeneratedNonce() {
        CryptoResult encrypted = provider.encrypt("Hello AES-GCM", AES_256_KEY, null);

        assertThat(encrypted.result()).isNotBlank();
        assertThat(encrypted.algorithm()).isEqualTo("AES/GCM/NoPadding");
        assertThat(Base64.getDecoder().decode(encrypted.iv())).hasSize(12);

        CryptoResult decrypted = provider.decrypt(encrypted.result(), AES_256_KEY, encrypted.iv());

        assertThat(decrypted.result()).isEqualTo("Hello AES-GCM");
        assertThat(decrypted.iv()).isEqualTo(encrypted.iv());
    }

    @Test
    void encryptUsesProvidedBase64NonceWhenPresent() {
        String iv = Base64.getEncoder().encodeToString("123456789012".getBytes(StandardCharsets.UTF_8));

        CryptoResult encrypted = provider.encrypt("controlled nonce", AES_256_KEY, iv);

        assertThat(encrypted.iv()).isEqualTo(iv);
    }

    @Test
    void encryptionRejectsInvalidAesKeyLength() {
        assertThatThrownBy(() -> provider.encrypt("data", "short-key", null))
                .isInstanceOf(InvalidCryptoInputException.class)
                .hasMessageContaining("secretKey must be 16, 24, or 32 UTF-8 bytes");
    }

    @Test
    void decryptionRejectsTamperedCiphertext() {
        CryptoResult encrypted = provider.encrypt("integrity checked", AES_256_KEY, null);
        byte[] tamperedBytes = Base64.getDecoder().decode(encrypted.result());
        tamperedBytes[0] = (byte) (tamperedBytes[0] ^ 1);
        String tamperedCiphertext = Base64.getEncoder().encodeToString(tamperedBytes);

        assertThatThrownBy(() -> provider.decrypt(tamperedCiphertext, AES_256_KEY, encrypted.iv()))
                .isInstanceOf(InvalidCryptoInputException.class)
                .hasMessageContaining("Unable to decrypt data");
    }

    @Test
    void decryptionRequiresNonce() {
        assertThatThrownBy(() -> provider.decrypt("ciphertext", AES_256_KEY, null))
                .isInstanceOf(InvalidCryptoInputException.class)
                .hasMessageContaining("iv is required");
    }
}
