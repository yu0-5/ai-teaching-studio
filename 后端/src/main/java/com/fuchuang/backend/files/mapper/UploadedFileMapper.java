package com.fuchuang.backend.files.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fuchuang.backend.files.entity.UploadedFileEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UploadedFileMapper extends BaseMapper<UploadedFileEntity> {
}
