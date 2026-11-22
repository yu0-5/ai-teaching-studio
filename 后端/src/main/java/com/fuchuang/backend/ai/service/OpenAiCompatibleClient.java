package com.fuchuang.backend.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fuchuang.backend.common.config.AiProperties;
import com.fuchuang.backend.common.exception.BusinessException;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class OpenAiCompatibleClient {

    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper;
    private RestClient restClient;

    @jakarta.annotation.PostConstruct
    public void init() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(aiProperties.getConnectTimeoutSeconds()));
        factory.setReadTimeout(Duration.ofSeconds(aiProperties.getReadTimeoutSeconds()));
        this.restClient = RestClient.builder().requestFactory(factory).baseUrl(aiProperties.getBaseUrl()).build();
    }

    public String createJsonCompletion(String systemPrompt, String userPrompt) {
        ensureConfigured();
        try {
            Map<String, Object> request = new LinkedHashMap<>();
            request.put("model", aiProperties.getModel());
            request.put("temperature", 0.3);
            request.put("response_format", Map.of("type", "json_object"));
            request.put("messages", List.of(Map.of("role", "system", "content", systemPrompt), Map.of("role", "user", "content", userPrompt)));

            String body = restClient.post()
                .uri(aiProperties.getChatPath())
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + aiProperties.getApiKey())
                .body(request)
                .retrieve()
                .body(String.class);

            JsonNode root = objectMapper.readTree(body);
            String content = root.path("choices").path(0).path("message").path("content").asText();
            if (!StringUtils.hasText(content)) {
                throw new BusinessException(HttpStatus.BAD_GATEWAY, "智能助手未返回内容");
            }
            return content;
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException(HttpStatus.BAD_GATEWAY, "智能助手请求失败：" + ex.getMessage());
        }
    }

    private void ensureConfigured() {
        if (!aiProperties.isEnabled()) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "智能助手服务未启用");
        }
        if (!StringUtils.hasText(aiProperties.getApiKey())) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "智能助手密钥未配置");
        }
    }
}
