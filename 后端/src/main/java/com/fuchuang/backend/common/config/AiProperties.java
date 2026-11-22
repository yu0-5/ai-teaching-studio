package com.fuchuang.backend.common.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.ai")
public class AiProperties {

    private boolean enabled = true;

    @NotBlank
    private String baseUrl;

    private String apiKey;

    @NotBlank
    private String model;

    @NotBlank
    private String chatPath = "/chat/completions";

    @Min(1)
    private int connectTimeoutSeconds = 15;

    @Min(1)
    private int readTimeoutSeconds = 90;
}
