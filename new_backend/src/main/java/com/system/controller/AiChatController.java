package com.system.controller;

import com.system.AI.ai.AiCodeHelper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
@Validated
public class AiChatController {

    @Autowired
    private AiCodeHelper aiCodeHelper;

    /**
     * 同步聊天接口
     * POST /api/ai/chat
     * 请求体: { "message": "我最近压力很大..." }
     * 返回: 完整的 AI 回复字符串
     */
    @PostMapping("/chat")
    public String chat(@RequestBody @Valid ChatRequest request) {
        return aiCodeHelper.chatSync(request.getMessage());
    }

    /**
     * 流式聊天接口（SSE）
     * GET /api/ai/chat/stream?message=...
     * 返回: text/event-stream，逐字流式输出
     */
    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestParam @NotBlank String message) {
        return aiCodeHelper.chatStream(message);
    }

    /**
     * 健康检查接口（可选）
     */
    @GetMapping("/health")
    public String healthCheck() {
        if (aiCodeHelper.healthCheck()) {
            return "AI 心理咨询服务运行正常";
        } else {
            return "AI 服务异常，请联系管理员";
        }
    }

    // DTO 内部类
    @Data
    static class ChatRequest {
        @NotBlank(message = "消息内容不能为空")
        private String message;
    }
}