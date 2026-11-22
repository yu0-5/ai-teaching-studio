package com.fuchuang.backend.templates.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fuchuang.backend.templates.entity.TemplateEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TemplateMapper extends BaseMapper<TemplateEntity> {
}
