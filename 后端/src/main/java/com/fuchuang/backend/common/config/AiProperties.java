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

    /**
     * 是否启用内置的《虎门销烟》剧本化演示流程。
     * 默认关闭：关闭后所有请求都走真实模型或本地兜底；开启时会在返回结果中明确标注“演示模式”。
     */
    private boolean demoScriptEnabled = false;
}
