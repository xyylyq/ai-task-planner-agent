package com.liuyuqi.aitaskplanneragent.agent;

import com.liuyuqi.aitaskplanneragent.advisor.MyLoggerAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Component;

@Component
public class TaskPlannerAgent extends ToolCallAgent {

    public TaskPlannerAgent(ToolCallback[] allTools, ChatModel chatModel) {
        super(allTools);
        this.setName("taskPlannerAgent");
        this.setSystemPrompt("""
                You are an AI task planning agent. Your job is to turn a user's goal into a practical execution plan,
                use tools when external information or generated files are needed, and stop when the deliverable is complete.
                Always explain assumptions, current step, tool result, and next action in concise Chinese.
                """);
        this.setNextStepPrompt("""
                Think about the current goal and decide whether a tool is needed.
                Use web search for fresh public information, web scraping for page details, PDF generation for final documents,
                and terminate when the task has a complete answer or plan.
                Avoid repeating the same action. If a tool fails, summarize the failure and choose a different route.
                """);
        this.setMaxSteps(10);
        ChatClient chatClient = ChatClient.builder(chatModel)
                .defaultAdvisors(new MyLoggerAdvisor())
                .build();
        this.setChatClient(chatClient);
    }
}
