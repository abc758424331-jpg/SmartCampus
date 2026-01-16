package com.smartcampus.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("workflow_request")
public class WorkflowRequest {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 申请人
     */
    /**
     * 申请人
     */
    private Long userId;

    /**
     * 申请人角色 (student, teacher) - To disambiguate IDs
     */
    private String userRole;

    /**
     * leave=请假, booking=预约
     */
    private String type;

    private String title;

    private String reason;

    /**
     * 关联资源ID
     */
    private Long targetId;

    /**
     * 关联座位ID (Optional)
     */
    private Long seatId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    /**
     * pending, approved, rejected, completed
     */
    private String status;

    /**
     * 审批意见
     */
    private String auditComment;

    private LocalDateTime createTime;
}
