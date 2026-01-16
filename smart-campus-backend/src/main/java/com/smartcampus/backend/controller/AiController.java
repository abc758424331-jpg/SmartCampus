package com.smartcampus.backend.controller;

import com.smartcampus.backend.common.Result;
import com.smartcampus.backend.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/chat")
public class AiController {

    @Autowired
    private AiService aiService;

    @Autowired
    private com.smartcampus.backend.service.IAiChatMessageService chatMessageService;

    @PostMapping("/send")
    public Result<String> chat(@RequestParam String query, @RequestParam Long userId) {
        String response = aiService.handleUserQuery(userId, query);
        System.out.println(">>> Controller finished. Returning response length: "
                + (response == null ? "null" : response.length()));
        return Result.success(response);
    }

    @GetMapping("/history")
    public Result<java.util.List<com.smartcampus.backend.entity.AiChatMessage>> getHistory(@RequestParam Long userId) {
        return Result.success(chatMessageService.getHistory(userId));
    }
}
