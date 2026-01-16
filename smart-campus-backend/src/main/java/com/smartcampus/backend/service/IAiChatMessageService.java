package com.smartcampus.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.backend.entity.AiChatMessage;

import com.smartcampus.backend.entity.AiChatMessage;
import java.util.List;

public interface IAiChatMessageService extends IService<AiChatMessage> {
    List<AiChatMessage> getHistory(Long userId);
}
