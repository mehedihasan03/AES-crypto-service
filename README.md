# AES Crypto Service

Small Spring Boot service for AES encryption and decryption using `AES/GCM/NoPadding`.

The project keeps the small-service style of the existing Triple-DES project, but separates HTTP handling, application logic, crypto implementation, DTOs, validation, and exception handling.

## Proposed Structure

```text
src/main/java/net/celloscope/aes/
├── AesCryptoApplication.java
├── config/
│   ├── AesCryptoProperties.java
│   └── CryptoConfig.java
├── controller/
│   └── CryptoController.java
├── crypto/
│   ├── AesGcmCryptoProvider.java
│   ├── CryptoProvider.java
│   └── CryptoResult.java
├── dto/
│   ├── request/
│   │   ├── DecryptRequest.java
│   │   └── EncryptRequest.java
│   └── response/
│       ├── CryptoMetadata.java
│       ├── CryptoResponse.java
│       └── ErrorResponse.java
├── exception/
│   ├── CryptoOperationException.java
│   └── InvalidCryptoInputException.java
├── handler/
│   └── GlobalExceptionHandler.java
└── service/
    ├── CryptoService.java
    └── impl/
        └── AesCryptoService.java
```

This is cleaner than the original Triple-DES version because crypto logic is no longer inside a single utility-style class tied directly to the controller. The controller only handles HTTP, the service owns the use case, and the crypto provider owns the algorithm details. That keeps the code small while making validation, tests, error handling, and future algorithms easier to maintain.

## Technology

- Spring Boot: `3.5.14`
- Java: `25`
- Gradle wrapper: `9.2.0`
- Web stack: Spring MVC
- Cipher: `AES/GCM/NoPadding`
- Data encoding: UTF-8 strings
- Ciphertext encoding: Base64
- Nonce/IV encoding: Base64

## API

Base path:

```text
/api/v1/crypto/aes
```

### Encrypt

```http
POST /api/v1/crypto/aes/encrypt
```

Request:

```json
{
  "data": "HelloWorld",
  "secretKey": "0123456789abcdef0123456789abcdef"
}
```

Optional fixed nonce/IV for controlled tests:

```json
{
  "data": "HelloWorld",
  "secretKey": "0123456789abcdef0123456789abcdef",
  "iv": "MTIzNDU2Nzg5MDEy"
}
```

Response:

```json
{
  "result": "Base64 ciphertext and authentication tag",
  "algorithm": "AES/GCM/NoPadding",
  "metadata": {
    "iv": "Base64 nonce",
    "tagLengthBits": 128
  }
}
```

### Decrypt

```http
POST /api/v1/crypto/aes/decrypt
```

Request:

```json
{
  "data": "Base64 ciphertext and authentication tag",
  "secretKey": "0123456789abcdef0123456789abcdef",
  "iv": "Base64 nonce returned by encryption"
}
```

Response:

```json
{
  "result": "HelloWorld",
  "algorithm": "AES/GCM/NoPadding",
  "metadata": {
    "iv": "Base64 nonce used for decryption",
    "tagLengthBits": 128
  }
}
```

## cURL Examples

Start the service:

```bash
./gradlew bootRun
```

Encrypt:

```bash
curl -s -X POST "http://localhost:8081/api/v1/crypto/aes/encrypt" \
  -H "Content-Type: application/json" \
  -d '{
    "data": "HelloWorld",
    "secretKey": "0123456789abcdef0123456789abcdef"
  }'
```

Decrypt:

```bash
curl -s -X POST "http://localhost:8081/api/v1/crypto/aes/decrypt" \
  -H "Content-Type: application/json" \
  -d '{
    "data": "<result from encrypt>",
    "secretKey": "0123456789abcdef0123456789abcdef",
    "iv": "<metadata.iv from encrypt>"
  }'
```

Validation error example:

```bash
curl -s -X POST "http://localhost:8081/api/v1/crypto/aes/encrypt" \
  -H "Content-Type: application/json" \
  -d '{}'
```

## Flow Diagram

```mermaid
sequenceDiagram
    autonumber
    participant Client
    participant Controller as CryptoController
    participant Service as AesCryptoService
    participant Provider as AesGcmCryptoProvider
    participant Cipher as Java Cipher API

    Client->>Controller: POST /encrypt JSON
    Controller->>Service: encrypt(request)
    Service->>Provider: encrypt(data, secretKey, iv)
    Provider->>Provider: Generate nonce if missing
    Provider->>Cipher: AES/GCM/NoPadding encrypt
    Cipher-->>Provider: Ciphertext + authentication tag
    Provider-->>Service: CryptoResult
    Service-->>Controller: CryptoResponse
    Controller-->>Client: JSON result + metadata.iv

    Client->>Controller: POST /decrypt JSON
    Controller->>Service: decrypt(request)
    Service->>Provider: decrypt(data, secretKey, iv)
    Provider->>Cipher: AES/GCM/NoPadding decrypt and verify tag
    Cipher-->>Provider: Plaintext bytes
    Provider-->>Service: CryptoResult
    Service-->>Controller: CryptoResponse
    Controller-->>Client: JSON plaintext result
```

## Security Notes

- AES-GCM uses a 12-byte nonce and 128-bit authentication tag by default.
- Encryption generates a secure random nonce unless `iv` is explicitly provided.
- The encrypted `result` contains ciphertext plus the GCM authentication tag, Base64 encoded.
- The `iv` is not secret, but it must be unique for the same key. Reusing an AES-GCM nonce with the same key is unsafe.
- `secretKey` is treated as a UTF-8 AES key and must be exactly 16, 24, or 32 bytes.
- Do not log plaintext, ciphertext, secret keys, or IVs in production logs.
- For production systems, prefer managed key storage such as Vault, KMS, or an HSM instead of accepting raw keys from clients.

## Run Tests

```bash
./gradlew test
```
