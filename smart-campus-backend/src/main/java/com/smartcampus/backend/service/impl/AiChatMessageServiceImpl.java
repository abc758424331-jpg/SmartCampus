package com.smartcampus.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.backend.entity.AiChatMessage;
import com.smartcampus.backend.mapper.AiChatMessageMapper;
import com.smartcampus.backend.service.IAiChatMessageService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class AiChatMessageServiceImpl extends ServiceImpl<AiChatMessageMapper, AiChatMessage>
                implements IAiChatMessageService {

        @Override
        public List<AiChatMessage> getHistory(Long userId) {
                // Fetch latest 50 messages
                List<AiChatMessage> list = this.lambdaQuery()
                                .eq(AiChatMessage::getSessionId, 1L) // Mock Session
                                .orderByDesc(AiChatMessage::getCreateTime)
                                .last("LIMIT 50")
                                .list();

                // Reverse to chronological order
                if (list != null) {
                        Collections.reverse(list);
                        return list;
                }
                return new ArrayList<>();
        }
}
