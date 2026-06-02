package net.celloscope.aes.crypto;

public record CryptoResult(
        String result,
        String algorithm,
        String iv,
        int tagLengthBits
) {
}
