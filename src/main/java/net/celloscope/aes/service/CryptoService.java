package net.celloscope.aes.service;

import net.celloscope.aes.dto.request.DecryptRequest;
import net.celloscope.aes.dto.request.EncryptRequest;
import net.celloscope.aes.dto.response.CryptoResponse;

public interface CryptoService {

    CryptoResponse encrypt(EncryptRequest request);

    CryptoResponse decrypt(DecryptRequest request);
}
