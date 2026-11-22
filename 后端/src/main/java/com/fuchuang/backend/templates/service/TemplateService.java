package com.fuchuang.backend.templates.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fuchuang.backend.common.util.JsonHelper;
import com.fuchuang.backend.templates.dto.TemplateResponse;
import com.fuchuang.backend.templates.entity.TemplateEntity;
import com.fuchuang.backend.templates.mapper.TemplateMapper;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TemplateService {

    private final TemplateMapper templateMapper;
    private final JsonHelper jsonHelper;

    public List<TemplateResponse> listActiveTemplates() {
        return templateMapper.selectList(new LambdaQueryWrapper<TemplateEntity>()
                .eq(TemplateEntity::getActive, true)
                .orderByAsc(TemplateEntity::getSortOrder))
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private TemplateResponse toResponse(TemplateEntity entity) {
        List<String> tags = entity.getTagsJson() == null || entity.getTagsJson().isBlank()
            ? Collections.emptyList()
            : jsonHelper.fromJson(entity.getTagsJson(), new TypeReference<List<String>>() { });
        return new TemplateResponse(
            entity.getId(),
            entity.getName(),
            entity.getCategory(),
            entity.getDescription(),
            entity.getAccent(),
            entity.getPreview(),
            tags
        );
    }
}
