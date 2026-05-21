package com.liuyuqi.aitaskplanneragent.agent;

import cn.hutool.core.util.StrUtil;
import com.liuyuqi.aitaskplanneragent.agent.model.AgentState;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Data
@Slf4j
public abstract class BaseAgent {

    private String name;
    private String systemPrompt;
    private String nextStepPrompt;
    private AgentState state = AgentState.IDLE;
    private int currentStep = 0;
    private int maxSteps = 10;
    private ChatClient chatClient;
    private List<Message> messageList = new ArrayList<>();

    public String run(String userPrompt) {
        if (state != AgentState.IDLE) {
            throw new IllegalStateException("Agent is not idle: " + state);
        }
        if (StrUtil.isBlank(userPrompt)) {
            throw new IllegalArgumentException("User prompt cannot be blank");
        }
        state = AgentState.RUNNING;
        messageList.add(new UserMessage(userPrompt));
        List<String> results = new ArrayList<>();
        try {
            for (int i = 0; i < maxSteps && state != AgentState.FINISHED; i++) {
                currentStep = i + 1;
                String stepResult = step();
                results.add("Step " + currentStep + ": " + stepResult);
            }
            if (currentStep >= maxSteps && state != AgentState.FINISHED) {
                state = AgentState.FINISHED;
                results.add("Terminated: reached max steps (" + maxSteps + ")");
            }
            return String.join("\n", results);
        } catch (Exception e) {
            state = AgentState.ERROR;
            log.error("Agent execution failed", e);
            return "执行失败：" + e.getMessage();
        } finally {
            cleanup();
        }
    }

    public SseEmitter runStream(String userPrompt) {
        SseEmitter emitter = new SseEmitter(300000L);
        CompletableFuture.runAsync(() -> {
            try {
                if (state != AgentState.IDLE) {
                    emitter.send("错误：Agent 当前状态不可执行：" + state);
                    emitter.complete();
                    return;
                }
                if (StrUtil.isBlank(userPrompt)) {
                    emitter.send("错误：任务目标不能为空");
                    emitter.complete();
                    return;
                }
                state = AgentState.RUNNING;
                messageList.add(new UserMessage(userPrompt));
                for (int i = 0; i < maxSteps && state != AgentState.FINISHED; i++) {
                    currentStep = i + 1;
                    emitter.send("Step " + currentStep + ": " + step());
                }
                if (currentStep >= maxSteps && state != AgentState.FINISHED) {
                    state = AgentState.FINISHED;
                    emitter.send("执行结束：达到最大步数 " + maxSteps);
                }
                emitter.complete();
            } catch (Exception e) {
                state = AgentState.ERROR;
                log.error("Agent stream execution failed", e);
                try {
                    emitter.send("执行失败：" + e.getMessage());
                    emitter.complete();
                } catch (IOException ioException) {
                    emitter.completeWithError(ioException);
                }
            } finally {
                cleanup();
            }
        });
        emitter.onTimeout(() -> {
            state = AgentState.ERROR;
            cleanup();
        });
        return emitter;
    }

    public abstract String step();

    protected void cleanup() {
    }
}
