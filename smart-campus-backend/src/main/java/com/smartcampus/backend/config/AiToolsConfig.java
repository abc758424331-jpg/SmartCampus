package com.smartcampus.backend.config;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.smartcampus.backend.entity.WorkflowRequest;
import com.smartcampus.backend.service.IWorkflowRequestService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

@Configuration
@Slf4j
public class AiToolsConfig {

    /**
     * Define the Java Bean for the Tool Input
     */
    @Data
    @JsonClassDescription("请假申请参数")
    public static class LeaveRequestInput {
        @JsonProperty(required = true)
        @JsonPropertyDescription("请假类型：sick(病假), personal(事假)")
        private String type;

        @JsonProperty(required = true)
        @JsonPropertyDescription("开始时间，格式 YYYY-MM-DD HH:mm:ss")
        private String startTime;

        @JsonProperty(required = true)
        @JsonPropertyDescription("请假天数")
        private Integer days;

        @JsonProperty(required = true)
        @JsonPropertyDescription("请假原因")
        private String reason;
    }

    /**
     * Register the Function as a Bean
     */
    @Bean
    @Description("提交请假申请")
    public Function<LeaveRequestInput, String> applyLeave(IWorkflowRequestService workflowService) {
        return request -> {
            log.info("AI calling applyLeave: {}", request);
            System.out.println(">>> AI TOOL CALL: applyLeave triggered with " + request);

            // Validate
            if (request.getStartTime() == null || request.getType() == null) {
                return "失败: 缺少必要参数(开始时间或类型)";
            }

            // Convert to Entity
            WorkflowRequest entity = new WorkflowRequest();
            entity.setType("leave"); // Forced type
            entity.setTitle("AI代申请: " + request.getType());
            entity.setReason(request.getReason());
            // entity.setUserId() -> In real app, we need to pass userId via Context or
            // ThreadLocal
            // For now, we hardcode or assume the Service can handle it if we pass it
            // explicitly.
            // But Function interface is limited.
            // A common pattern is to include userId in the tool input or handle it in the
            // ChatController before calling AI.
            // Let's assume User ID 1 for demo purposes if not provided.
            entity.setUserId(1L);
            entity.setUserRole("student");

            try {
                // Parse Time (Simple for demo)
                try {
                    // Try parsing "2026-01-01 12:00:00"
                    entity.setStartTime(java.time.LocalDateTime.parse(request.getStartTime(),
                            java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                } catch (Exception e) {
                    // Try parsing "2026-01-01"
                    try {
                        entity.setStartTime(java.time.LocalDate.parse(request.getStartTime()).atStartOfDay());
                    } catch (Exception e2) {
                        return "失败: 时间格式错误，请使用 YYYY-MM-DD HH:mm:ss";
                    }
                }

                entity.setEndTime(entity.getStartTime().plusDays(request.getDays()));

                workflowService.submitRequest(entity);
                return "申请提交成功！审批状态: pending";
            } catch (Exception e) {
                log.error("Failed to submit leave", e);
                return "提交失败: " + e.getMessage();
            }
        };
    }
}
