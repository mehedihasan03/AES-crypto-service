package net.celloscope.aes.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import net.celloscope.aes.crypto.CryptoProvider;
import net.celloscope.aes.crypto.CryptoResult;
import net.celloscope.aes.dto.request.DecryptRequest;
import net.celloscope.aes.dto.request.EncryptRequest;
import net.celloscope.aes.dto.response.CryptoResponse;
import org.junit.jupiter.api.Test;

class AesCryptoServiceTest {

    @Test
    void encryptDelegatesToProviderAndMapsResponse() {
        CryptoProvider provider = new CryptoProvider() {
            @Override
            public String algorithm() {
                return "AES/GCM/NoPadding";
            }

            @Override
            public CryptoResult encrypt(String plainText, String secretKey, String iv) {
                return new CryptoResult("ciphertext", algorithm(), "nonce", 128);
            }

            @Override
            public CryptoResult decrypt(String cipherText, String secretKey, String iv) {
                return new CryptoResult("plaintext", algorithm(), iv, 128);
            }
        };

        AesCryptoService service = new AesCryptoService(provider);

        CryptoResponse response = service.encrypt(new EncryptRequest("plain", "0123456789abcdef", null));

        assertThat(response.result()).isEqualTo("ciphertext");
        assertThat(response.algorithm()).isEqualTo("AES/GCM/NoPadding");
        assertThat(response.metadata().iv()).isEqualTo("nonce");
        assertThat(response.metadata().tagLengthBits()).isEqualTo(128);
    }

    @Test
    void decryptDelegatesToProviderAndMapsResponse() {
        CryptoProvider provider = new CryptoProvider() {
            @Override
            public String algorithm() {
                return "AES/GCM/NoPadding";
            }

            @Override
            public CryptoResult encrypt(String plainText, String secretKey, String iv) {
                return new CryptoResult("ciphertext", algorithm(), iv, 128);
            }

            @Override
            public CryptoResult decrypt(String cipherText, String secretKey, String iv) {
                return new CryptoResult("plaintext", algorithm(), iv, 128);
            }
        };

        AesCryptoService service = new AesCryptoService(provider);

        CryptoResponse response = service.decrypt(new DecryptRequest("ciphertext", "0123456789abcdef", "nonce"));

        assertThat(response.result()).isEqualTo("plaintext");
        assertThat(response.algorithm()).isEqualTo("AES/GCM/NoPadding");
        assertThat(response.metadata().iv()).isEqualTo("nonce");
        assertThat(response.metadata().tagLengthBits()).isEqualTo(128);
    }
}
