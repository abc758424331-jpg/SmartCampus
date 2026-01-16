package com.smartcampus.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.backend.entity.WorkflowRequest;
import java.util.List;

public interface IWorkflowRequestService extends IService<WorkflowRequest> {
    boolean submitRequest(WorkflowRequest request);

    List<WorkflowRequest> listByUserId(Long userId);

    boolean cancelAllPending(Long userId);
}
