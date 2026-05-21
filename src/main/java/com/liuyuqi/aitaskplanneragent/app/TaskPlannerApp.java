package com.liuyuqi.aitaskplanneragent.app;

import com.liuyuqi.aitaskplanneragent.advisor.MyLoggerAdvisor;
import com.liuyuqi.aitaskplanneragent.rag.QueryRewriter;
import com.liuyuqi.aitaskplanneragent.rag.TaskRagAdvisorFactory;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
@Slf4j
public class TaskPlannerApp {

    private static final String SYSTEM_PROMPT = """
            你是 AI 任务规划智能体系统的后端助手，负责把用户目标拆解为可执行计划。
            回答时要先澄清目标、约束和交付物，再给出步骤、依赖、风险和下一步行动。
            对不确定的信息要明确说明假设，避免编造外部事实。
            """;

    private final ChatClient chatClient;

    @Resource
    private VectorStore taskVectorStore;

    @Resource
    private QueryRewriter queryRewriter;

    @Resource
    private ToolCallback[] allTools;

    @Autowired(required = false)
    private ToolCallbackProvider toolCallbackProvider;

    public TaskPlannerApp(ChatModel chatModel) {
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(20)
                .build();
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        new MyLoggerAdvisor()
                )
                .build();
    }

    public String chat(String message, String chatId) {
        ChatResponse response = chatClient.prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .chatResponse();
        return response.getResult().getOutput().getText();
    }

    public Flux<String> chatStream(String message, String chatId) {
        return chatClient.prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .stream()
                .content();
    }

    public String chatWithRag(String message, String chatId) {
        String rewrittenMessage = queryRewriter.doQueryRewrite(message);
        ChatResponse response = chatClient.prompt()
                .user(rewrittenMessage)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .advisors(TaskRagAdvisorFactory.createTaskRagAdvisor(taskVectorStore))
                .call()
                .chatResponse();
        return response.getResult().getOutput().getText();
    }

    public String chatWithTools(String message, String chatId) {
        ChatResponse response = chatClient.prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .toolCallbacks(allTools)
                .call()
                .chatResponse();
        return response.getResult().getOutput().getText();
    }

    public String chatWithMcp(String message, String chatId) {
        if (toolCallbackProvider == null) {
            return "MCP client is not enabled. Configure spring.ai.mcp.client.stdio.servers-configuration first.";
        }
        ChatResponse response = chatClient.prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .toolCallbacks(toolCallbackProvider)
                .call()
                .chatResponse();
        return response.getResult().getOutput().getText();
    }
}
