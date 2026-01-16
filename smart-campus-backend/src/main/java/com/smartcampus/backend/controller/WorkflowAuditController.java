package com.smartcampus.backend.controller;

import com.smartcampus.backend.common.Result;
import com.smartcampus.backend.entity.WorkflowAudit;
import com.smartcampus.backend.service.IWorkflowAuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workflow/audit")
public class WorkflowAuditController {

    @Autowired
    private IWorkflowAuditService workflowAuditService;

    @Autowired
    private com.smartcampus.backend.service.IWorkflowRequestService requestService;

    @PostMapping("/audit")
    public Result<Boolean> audit(@RequestBody java.util.Map<String, Object> params) {
        Long requestId = Long.valueOf(params.get("id").toString());
        String status = (String) params.get("status");
        String comment = (String) params.get("auditComment");

        // 1. Update Request Status
        com.smartcampus.backend.entity.WorkflowRequest req = new com.smartcampus.backend.entity.WorkflowRequest();
        req.setId(requestId);
        req.setStatus(status);
        req.setAuditComment(comment); // Also save comment to request for easy display
        // req.setAuditTime(LocalDateTime.now()); // Entity might not have auditTime,
        // let's skip or add if needed.
        // Checking entity from Step 749: it does NOT have auditTime. It has
        // auditComment.
        requestService.updateById(req);

        // 2. Save Audit Log
        WorkflowAudit audit = new WorkflowAudit();
        audit.setRequestId(requestId);
        audit.setResult("approved".equals(status) ? 1 : 2);
        audit.setComment(comment);
        audit.setCreateTime(java.time.LocalDateTime.now());
        audit.setAuditorId(1L); // Mock Teacher ID

        return Result.success(workflowAuditService.save(audit));
    }
}
