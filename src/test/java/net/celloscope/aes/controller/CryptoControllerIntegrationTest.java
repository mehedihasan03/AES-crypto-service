package net.celloscope.aes.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class CryptoControllerIntegrationTest {

    private static final String AES_256_KEY = "0123456789abcdef0123456789abcdef";

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    @Autowired
    CryptoControllerIntegrationTest(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    @Test
    void encryptAndDecryptOverHttp() throws Exception {
        MvcResult encryptionResult = mockMvc.perform(post("/api/v1/crypto/aes/encrypt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "data", "Hello from HTTP",
                                "secretKey", AES_256_KEY
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.algorithm").value("AES/GCM/NoPadding"))
                .andExpect(jsonPath("$.metadata.iv").isNotEmpty())
                .andReturn();

        JsonNode encryptedJson = objectMapper.readTree(encryptionResult.getResponse().getContentAsString());
        String ciphertext = encryptedJson.get("result").asText();
        String iv = encryptedJson.get("metadata").get("iv").asText();

        mockMvc.perform(post("/api/v1/crypto/aes/decrypt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "data", ciphertext,
                                "secretKey", AES_256_KEY,
                                "iv", iv
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("Hello from HTTP"))
                .andExpect(jsonPath("$.algorithm").value("AES/GCM/NoPadding"))
                .andExpect(jsonPath("$.metadata.iv").value(iv));
    }

    @Test
    void validationErrorsReturnBadRequestBody() throws Exception {
        mockMvc.perform(post("/api/v1/crypto/aes/encrypt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.details").isArray());
    }
}
