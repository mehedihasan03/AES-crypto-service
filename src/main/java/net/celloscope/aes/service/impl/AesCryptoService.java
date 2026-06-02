package net.celloscope.aes.service.impl;

import net.celloscope.aes.crypto.CryptoProvider;
import net.celloscope.aes.crypto.CryptoResult;
import net.celloscope.aes.dto.request.DecryptRequest;
import net.celloscope.aes.dto.request.EncryptRequest;
import net.celloscope.aes.dto.response.CryptoMetadata;
import net.celloscope.aes.dto.response.CryptoResponse;
import net.celloscope.aes.service.CryptoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AesCryptoService implements CryptoService {

    private final CryptoProvider cryptoProvider;

    @Autowired
    public AesCryptoService(CryptoProvider cryptoProvider) {
        this.cryptoProvider = cryptoProvider;
    }

    @Override
    public CryptoResponse encrypt(EncryptRequest request) {
        CryptoResult result = cryptoProvider.encrypt(request.data(), request.secretKey(), request.iv());
        return toResponse(result);
    }

    @Override
    public CryptoResponse decrypt(DecryptRequest request) {
        CryptoResult result = cryptoProvider.decrypt(request.data(), request.secretKey(), request.iv());
        return toResponse(result);
    }

    private CryptoResponse toResponse(CryptoResult result) {
        return new CryptoResponse(
                result.result(),
                result.algorithm(),
                new CryptoMetadata(result.iv(), result.tagLengthBits())
        );
    }
}
