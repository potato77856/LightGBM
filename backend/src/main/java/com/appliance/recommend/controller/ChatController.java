package com.appliance.recommend.controller;

import com.appliance.recommend.common.Result;
import com.appliance.recommend.entity.ChatSession;
import com.appliance.recommend.entity.ChatMessage;
import com.appliance.recommend.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping("/session")
    public Result<ChatSession> createSession(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        return Result.success(chatService.createSession(userId));
    }

    @GetMapping("/sessions/{userId}")
    public Result<List<ChatSession>> getSessionsByUserId(@PathVariable Long userId) {
        return Result.success(chatService.getSessionsByUserId(userId));
    }

    @GetMapping("/messages/{sessionId}")
    public Result<List<ChatMessage>> getMessagesBySessionId(@PathVariable Long sessionId) {
        return Result.success(chatService.getMessagesBySessionId(sessionId));
    }

    @PostMapping("/message")
    public Result<ChatMessage> addMessage(@RequestBody Map<String, Object> params) {
        Long sessionId = Long.valueOf(params.get("sessionId").toString());
        Integer sender = Integer.valueOf(params.get("sender").toString());
        String content = params.get("content").toString();
        return Result.success(chatService.addMessage(sessionId, sender, content));
    }
}
