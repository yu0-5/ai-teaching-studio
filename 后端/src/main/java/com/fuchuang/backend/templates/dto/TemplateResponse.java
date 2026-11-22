package com.fuchuang.backend.templates.dto;

import java.util.List;

public record TemplateResponse(
    String id,
    String name,
    String category,
    String description,
    String accent,
    String preview,
    List<String> tags
) {
}
