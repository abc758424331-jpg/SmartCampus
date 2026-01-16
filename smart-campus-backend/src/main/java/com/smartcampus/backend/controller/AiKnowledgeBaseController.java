package com.smartcampus.backend.controller;

import com.smartcampus.backend.common.Result;
import com.smartcampus.backend.entity.AiKnowledgeBase;
import com.smartcampus.backend.service.IAiKnowledgeBaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai/knowledge")
public class AiKnowledgeBaseController {

    @Autowired
    private IAiKnowledgeBaseService aiKnowledgeBaseService;

    @GetMapping("/list")
    public Result<List<AiKnowledgeBase>> list() {
        return Result.success(aiKnowledgeBaseService.list());
    }

    @PostMapping("/add")
    public Result<Boolean> add(@RequestBody AiKnowledgeBase kb) {
        return Result.success(aiKnowledgeBaseService.save(kb));
    }
}
