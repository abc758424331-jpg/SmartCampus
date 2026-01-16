package com.smartcampus.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.backend.entity.AiChatSession;
import com.smartcampus.backend.mapper.AiChatSessionMapper;
import com.smartcampus.backend.service.IAiChatSessionService;
import org.springframework.stereotype.Service;

@Service
public class AiChatSessionServiceImpl extends ServiceImpl<AiChatSessionMapper, AiChatSession>
        implements IAiChatSessionService {
}
