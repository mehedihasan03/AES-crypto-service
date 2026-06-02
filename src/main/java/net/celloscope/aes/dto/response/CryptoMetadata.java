package net.celloscope.aes.dto.response;

public record CryptoMetadata(
        String iv,
        int tagLengthBits
) {
}
