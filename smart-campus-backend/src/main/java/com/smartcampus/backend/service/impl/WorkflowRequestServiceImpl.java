package com.smartcampus.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.backend.entity.WorkflowRequest;
import com.smartcampus.backend.mapper.WorkflowRequestMapper;
import com.smartcampus.backend.service.IWorkflowRequestService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class WorkflowRequestServiceImpl extends ServiceImpl<WorkflowRequestMapper, WorkflowRequest>
                implements IWorkflowRequestService {

        @Override
        public boolean submitRequest(WorkflowRequest request) {
                System.out.println(">>> Service submitting request: " + request);

                // Validation: Check for time overlap
                // Validation: Check for time overlap (Only for Leave requests)
                if ("leave".equals(request.getType()) && request.getStartTime() != null
                                && request.getEndTime() != null) {
                        Long count = this.lambdaQuery()
                                        .eq(WorkflowRequest::getUserId, request.getUserId())
                                        .ne(WorkflowRequest::getStatus, "rejected")
                                        .eq(WorkflowRequest::getType, "leave") // Only check against other leaves? Or
                                                                               // all? Let's check all just in case, but
                                                                               // usually leave vs leave
                                        .lt(WorkflowRequest::getStartTime, request.getEndTime())
                                        .gt(WorkflowRequest::getEndTime, request.getStartTime())
                                        .count();

                        if (count > 0) {
                                System.out.println(">>> Validation failed: Time overlap detected for user "
                                                + request.getUserId());
                                return false;
                        }
                }

                request.setStatus("pending");
                request.setCreateTime(java.time.LocalDateTime.now());
                boolean saved = this.save(request);
                System.out.println(">>> Service saved result: " + saved + ", New ID: " + request.getId());
                return saved;
        }

        @Override
        public List<WorkflowRequest> listByUserId(Long userId) {
                return list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowRequest>()
                                .eq(WorkflowRequest::getUserId, userId)
                                .orderByDesc(WorkflowRequest::getCreateTime));
        }

        @Override
        public boolean cancelAllPending(Long userId) {
                // Physically delete pending requests for simplicity
                return this.remove(
                                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowRequest>()
                                                .eq(WorkflowRequest::getUserId, userId)
                                                .eq(WorkflowRequest::getStatus, "pending"));
        }
}
