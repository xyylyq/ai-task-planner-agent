package com.liuyuqi.aitaskplanneragent.rag;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;

public class TaskContextualQueryAugmenterFactory {

    private TaskContextualQueryAugmenterFactory() {
    }

    public static ContextualQueryAugmenter createInstance() {
        PromptTemplate emptyContextPromptTemplate = new PromptTemplate("""
                当前知识库没有检索到和问题足够相关的任务规划资料。
                请明确告知用户无法基于知识库回答，并建议补充任务背景、业务资料或约束条件。
                """);
        return ContextualQueryAugmenter.builder()
                .allowEmptyContext(false)
                .emptyContextPromptTemplate(emptyContextPromptTemplate)
                .build();
    }
}
