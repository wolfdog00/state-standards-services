package com.worldbook.standards.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelRequest;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelResponse;

import java.util.List;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
public class BedrockService {

    private final BedrockRuntimeClient bedrockRuntimeClient;
    private final ObjectMapper objectMapper;
    private final String modelId;
    private final int maxTokens;
    private final double temperature;

    /**
     * Invoke Claude via Bedrock Messages API and return the text response
     */
    public String invoke(String prompt) {
        try {
            Map<String, Object> requestBody = Map.of(
                "anthropic_version", "bedrock-2023-05-31",
                "max_tokens", maxTokens,
                "temperature", temperature,
                "messages", List.of(
                    Map.of(
                        "role", "user",
                        "content", prompt
                    )
                )
            );

            String jsonBody = objectMapper.writeValueAsString(requestBody);

            InvokeModelRequest invokeRequest = InvokeModelRequest.builder()
                .modelId(modelId)
                .contentType("application/json")
                .accept("application/json")
                .body(SdkBytes.fromUtf8String(jsonBody))
                .build();

            InvokeModelResponse response = bedrockRuntimeClient.invokeModel(invokeRequest);
            String responseBody = response.body().asUtf8String();

            @SuppressWarnings("unchecked")
            Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> content = (List<Map<String, Object>>) responseMap.get("content");

            if (content != null && !content.isEmpty()) {
                return (String) content.get(0).get("text");
            }

            log.warn("Empty response from Bedrock");
            return null;
        } catch (Exception e) {
            log.error("Error invoking Bedrock model {}: {}", modelId, e.getMessage(), e);
            throw new RuntimeException("Failed to invoke Bedrock model: " + modelId, e);
        }
    }

    /**
     * Get the model ID for output metadata
     */
    public String getModelId() {
        return modelId;
    }
}
