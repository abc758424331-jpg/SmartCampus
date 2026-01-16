package com.smartcampus.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.backend.entity.AiKnowledgeBase;
import com.smartcampus.backend.mapper.AiKnowledgeBaseMapper;
import com.smartcampus.backend.service.IAiKnowledgeBaseService;
import org.springframework.stereotype.Service;

@Service
public class AiKnowledgeBaseServiceImpl extends ServiceImpl<AiKnowledgeBaseMapper, AiKnowledgeBase>
        implements IAiKnowledgeBaseService {
}
