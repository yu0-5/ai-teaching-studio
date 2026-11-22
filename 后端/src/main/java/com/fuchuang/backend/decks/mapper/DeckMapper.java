package com.fuchuang.backend.decks.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fuchuang.backend.decks.entity.DeckEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DeckMapper extends BaseMapper<DeckEntity> {
}
