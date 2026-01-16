package com.smartcampus.backend.controller;

import com.smartcampus.backend.common.Result;
import com.smartcampus.backend.entity.WorkflowRequest;
import com.smartcampus.backend.service.IWorkflowRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workflow/request")
public class WorkflowRequestController {

    @Autowired
    private IWorkflowRequestService workflowRequestService;

    @GetMapping("/list")
    public Result<List<WorkflowRequest>> list(@RequestParam(required = false) Long userId) {
        if (userId != null) {
            return Result.success(workflowRequestService.listByUserId(userId));
        }
        return Result.success(workflowRequestService.list());
    }

    @PostMapping("/submit")
    public Result<Boolean> submit(@RequestBody WorkflowRequest request) {
        return Result.success(workflowRequestService.submitRequest(request));
    }
}
