package com.liuyuqi.aitaskplanneragent.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ModelChatService {

    private static final String TASK_PLAN_TEMPLATE = """
            你是 AI 任务规划智能体系统的任务拆解助手。
            用户目标：{goal}
            任务约束：{constraints}
            期望交付物：{deliverable}

            请输出：
            1. 目标理解
            2. 执行步骤
            3. 需要调用的工具或外部能力
            4. 风险与兜底方案
            """;

    private static final String TASK_SYSTEM_TEMPLATE = """
            你是{agentName}，负责把用户目标拆解为可执行任务计划。
            当前任务类型：{taskType}。
            输出内容必须包含：目标理解、执行步骤、依赖资源、风险点和下一步行动。
            """;

    private final ChatClient chatClient;

    public ModelChatService(ChatModel chatModel) {
        this.chatClient = ChatClient.builder(chatModel).build();
    }

    public String chat(String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    public String planWithTemplate(String goal, String constraints, String deliverable) {
        PromptTemplate promptTemplate = new PromptTemplate(TASK_PLAN_TEMPLATE);
        Prompt prompt = promptTemplate.create(Map.of(
                "goal", goal,
                "constraints", constraints,
                "deliverable", deliverable
        ));
        return chatClient.prompt(prompt)
                .call()
                .content();
    }

    public String callWithTemplate(String message, String agentName, String taskType) {
        PromptTemplate promptTemplate = new PromptTemplate(TASK_SYSTEM_TEMPLATE);
        String systemPrompt = promptTemplate.render(Map.of(
                "agentName", agentName,
                "taskType", taskType
        ));
        return chatClient.prompt()
                .system(systemPrompt)
                .user(message)
                .call()
                .content();
    }
}
