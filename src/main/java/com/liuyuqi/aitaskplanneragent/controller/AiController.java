package com.liuyuqi.aitaskplanneragent.controller;

import com.liuyuqi.aitaskplanneragent.agent.TaskPlannerAgent;
import com.liuyuqi.aitaskplanneragent.app.TaskPlannerApp;
import com.liuyuqi.aitaskplanneragent.service.ModelChatService;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
public class AiController {

    @Resource
    private TaskPlannerApp taskPlannerApp;

    @Resource
    private ToolCallback[] allTools;

    @Resource
    private ChatModel chatModel;

    @Resource
    private ModelChatService modelChatService;

    @GetMapping("/model/chat")
    public String modelChat(String message) {
        return modelChatService.chat(message);
    }

    @GetMapping("/model/plan")
    public String planWithTemplate(String goal, String constraints, String deliverable) {
        return modelChatService.planWithTemplate(goal, constraints, deliverable);
    }

    @GetMapping("/chat/sync")
    public String chat(String message, String chatId) {
        return taskPlannerApp.chat(message, chatId);
    }

    @GetMapping("/chat/template")
    public String chatWithTemplate(String message, String agentName, String taskType) {
        return modelChatService.callWithTemplate(message, agentName, taskType);
    }

    @GetMapping(value = "/chat/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(String message, String chatId) {
        return taskPlannerApp.chatStream(message, chatId);
    }

    @GetMapping("/chat/rag")
    public String chatWithRag(String message, String chatId) {
        return taskPlannerApp.chatWithRag(message, chatId);
    }

    @GetMapping("/chat/tools")
    public String chatWithTools(String message, String chatId) {
        return taskPlannerApp.chatWithTools(message, chatId);
    }

    @GetMapping("/chat/mcp")
    public String chatWithMcp(String message, String chatId) {
        return taskPlannerApp.chatWithMcp(message, chatId);
    }

    @GetMapping("/agent/run")
    public SseEmitter runAgent(String message) {
        TaskPlannerAgent agent = new TaskPlannerAgent(allTools, chatModel);
        return agent.runStream(message);
    }
}
