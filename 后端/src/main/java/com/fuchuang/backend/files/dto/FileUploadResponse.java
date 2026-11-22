package com.fuchuang.backend.files.dto;

public record FileUploadResponse(
    String id,
    String name,
    String sizeLabel,
    String mimeType,
    String kind,
    String previewUrl,
    String downloadUrl
) {
}
