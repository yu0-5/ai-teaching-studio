package com.fuchuang.backend.templates.controller;

import com.fuchuang.backend.templates.dto.TemplateResponse;
import com.fuchuang.backend.templates.service.TemplateService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/templates")
@RequiredArgsConstructor
public class TemplateController {

    private final TemplateService templateService;

    @GetMapping
    public List<TemplateResponse> list() {
        return templateService.listActiveTemplates();
    }
}
