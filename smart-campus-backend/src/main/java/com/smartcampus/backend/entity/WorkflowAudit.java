package com.smartcampus.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("workflow_audit")
public class WorkflowAudit {
    @TableId(type = IdType.AUTO)
    private Long id;

    @com.baomidou.mybatisplus.annotation.TableField("request_id")
    private Long requestId;

    /**
     * -1代表AI自动审批
     */
    @com.baomidou.mybatisplus.annotation.TableField("auditor_id")
    private Long auditorId;

    /**
     * 1=Pass, 2=Reject
     */
    @com.baomidou.mybatisplus.annotation.TableField("result")
    private Integer result;

    @com.baomidou.mybatisplus.annotation.TableField("comment")
    private String comment;

    @com.baomidou.mybatisplus.annotation.TableField("create_time")
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public Long getAuditorId() {
        return auditorId;
    }

    public void setAuditorId(Long auditorId) {
        this.auditorId = auditorId;
    }

    public Integer getResult() {
        return result;
    }

    public void setResult(Integer result) {
        this.result = result;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
