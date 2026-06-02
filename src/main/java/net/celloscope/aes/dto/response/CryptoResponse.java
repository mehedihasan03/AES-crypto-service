package net.celloscope.aes.dto.response;

public record CryptoResponse(
        String result,
        String algorithm,
        CryptoMetadata metadata
) {
}
