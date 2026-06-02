package net.celloscope.aes.controller;

import jakarta.validation.Valid;
import net.celloscope.aes.dto.request.DecryptRequest;
import net.celloscope.aes.dto.request.EncryptRequest;
import net.celloscope.aes.dto.response.CryptoResponse;
import net.celloscope.aes.service.CryptoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/v1/crypto/aes")
public class CryptoController {

    private final CryptoService cryptoService;

    @Autowired
    public CryptoController(CryptoService cryptoService) {
        this.cryptoService = cryptoService;
    }

    @PostMapping("/encrypt")
    public ResponseEntity<CryptoResponse> encrypt(@Valid @RequestBody EncryptRequest request) {
        return ResponseEntity.ok(cryptoService.encrypt(request));
    }

    @PostMapping("/decrypt")
    public ResponseEntity<CryptoResponse> decrypt(@Valid @RequestBody DecryptRequest request) {
        return ResponseEntity.ok(cryptoService.decrypt(request));
    }
}
