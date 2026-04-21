package com.qijun.petboard.petsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qijun.petboard.petsystem.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 聊天记录 Mapper
 */
@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
}
