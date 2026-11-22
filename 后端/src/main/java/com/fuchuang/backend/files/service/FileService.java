package com.fuchuang.backend.files.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fuchuang.backend.auth.entity.UserEntity;
import com.fuchuang.backend.common.config.StorageProperties;
import com.fuchuang.backend.common.exception.BusinessException;
import com.fuchuang.backend.common.security.CurrentUserService;
import com.fuchuang.backend.common.util.FileLabelUtils;
import com.fuchuang.backend.files.dto.FileUploadResponse;
import com.fuchuang.backend.files.entity.UploadedFileEntity;
import com.fuchuang.backend.files.mapper.UploadedFileMapper;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FileService {

    private static final Set<String> DOCUMENT_EXTENSIONS = Set.of("pdf", "doc", "docx", "ppt", "pptx", "xls", "xlsx", "txt", "md", "csv", "json");
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("png", "jpg", "jpeg", "gif", "webp", "bmp");

    private final StorageProperties storageProperties;
    private final CurrentUserService currentUserService;
    private final UploadedFileMapper uploadedFileMapper;
    private final DocumentTextExtractor documentTextExtractor;

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(storageRoot());
        } catch (IOException ex) {
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "上传目录初始化失败");
        }
    }

    @Transactional
    public FileUploadResponse upload(MultipartFile file) {
        UserEntity user = currentUserService.requireCurrentUser();
        validate(file);
        String originalName = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String extension = extensionOf(originalName);
        String kind = inferKind(file.getContentType(), extension);
        String relativePath = buildRelativePath(extension);
        Path target = storageRoot().resolve(relativePath).normalize();
        try {
            Files.createDirectories(target.getParent());
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "文件保存失败");
        }
        String extractedText = "";
        if ("document".equals(kind)) {
            try (InputStream inputStream = file.getInputStream()) {
                extractedText = documentTextExtractor.extract(inputStream, originalName);
            } catch (IOException ex) {
                extractedText = "";
            }
        }
        UploadedFileEntity entity = new UploadedFileEntity();
        entity.setUserId(user.getId());
        entity.setOriginalName(originalName);
        entity.setStoragePath(relativePath.replace('\\', '/'));
        entity.setMimeType(resolveMimeType(file));
        entity.setSizeBytes(file.getSize());
        entity.setKind(kind);
        entity.setExtractedText(extractedText);
        uploadedFileMapper.insert(entity);
        return toResponse(entity);
    }

    public Resource loadResource(Long fileId) {
        UploadedFileEntity entity = requireOwnedFile(fileId);
        Path path = storageRoot().resolve(entity.getStoragePath()).normalize();
        if (!Files.exists(path)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "文件不存在");
        }
        return new FileSystemResource(path);
    }

    public MediaType loadMediaType(Long fileId) {
        UploadedFileEntity entity = requireOwnedFile(fileId);
        try {
            return MediaType.parseMediaType(entity.getMimeType());
        } catch (Exception ex) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    public UploadedFileEntity requireOwnedFile(Long fileId) {
        UserEntity user = currentUserService.requireCurrentUser();
        UploadedFileEntity entity = uploadedFileMapper.selectOne(new LambdaQueryWrapper<UploadedFileEntity>().eq(UploadedFileEntity::getId, fileId).eq(UploadedFileEntity::getUserId, user.getId()).last("limit 1"));
        if (entity == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "附件不存在");
        }
        return entity;
    }

    public FileUploadResponse toResponse(UploadedFileEntity entity) {
        String url = "/api/files/" + entity.getId() + "/content";
        String previewUrl = "image".equals(entity.getKind()) ? url : null;
        return new FileUploadResponse(String.valueOf(entity.getId()), entity.getOriginalName(), FileLabelUtils.formatFileSize(entity.getSizeBytes()), entity.getMimeType(), entity.getKind(), previewUrl, url);
    }

    private Path storageRoot() {
        return Path.of(storageProperties.getUploadDir()).toAbsolutePath().normalize();
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "请先选择要上传的文件");
        }
        if (file.getSize() > storageProperties.getMaxFileSizeBytes()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "文件大小不能超过 20MB");
        }
        String extension = extensionOf(file.getOriginalFilename());
        if (!IMAGE_EXTENSIONS.contains(extension) && !DOCUMENT_EXTENSIONS.contains(extension)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "暂不支持该文件类型");
        }
    }

    private String buildRelativePath(String extension) {
        String ym = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        return ym + "/" + UUID.randomUUID() + (extension.isBlank() ? "" : "." + extension);
    }

    private String resolveMimeType(MultipartFile file) {
        return StringUtils.hasText(file.getContentType()) ? file.getContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }

    private String inferKind(String mimeType, String extension) {
        String normalizedMime = mimeType == null ? "" : mimeType.toLowerCase(Locale.ROOT);
        if (normalizedMime.startsWith("image/") || IMAGE_EXTENSIONS.contains(extension)) {
            return "image";
        }
        if (DOCUMENT_EXTENSIONS.contains(extension)) {
            return "document";
        }
        return "other";
    }

    private String extensionOf(String fileName) {
        if (!StringUtils.hasText(fileName) || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
