package net.celloscope.aes.crypto;

public interface CryptoProvider {

    String algorithm();

    CryptoResult encrypt(String plainText, String secretKey, String iv);

    CryptoResult decrypt(String cipherText, String secretKey, String iv);
}
