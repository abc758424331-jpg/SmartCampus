package com.smartcampus.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("ai_knowledge_base")
public class AiKnowledgeBase {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String fileName;

    private String fileUrl;

    /**
     * 0=待处理, 1=完成
     */
    private Integer parseStatus;
}
