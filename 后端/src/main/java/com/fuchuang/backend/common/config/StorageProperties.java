package com.fuchuang.backend.common.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties {

    @NotBlank
    private String uploadDir;

    @Min(1)
    private long maxFileSizeBytes = 20L * 1024L * 1024L;

    private List<String> allowedOrigins = new ArrayList<>();
}
