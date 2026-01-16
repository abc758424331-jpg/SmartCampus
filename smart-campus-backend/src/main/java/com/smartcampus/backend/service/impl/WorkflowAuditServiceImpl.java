package com.smartcampus.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.backend.entity.WorkflowAudit;
import com.smartcampus.backend.mapper.WorkflowAuditMapper;
import com.smartcampus.backend.service.IWorkflowAuditService;
import org.springframework.stereotype.Service;

@Service
public class WorkflowAuditServiceImpl extends ServiceImpl<WorkflowAuditMapper, WorkflowAudit>
        implements IWorkflowAuditService {
}
