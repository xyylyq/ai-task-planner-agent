package com.liuyuqi.aitaskplanneragent.rag;

import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class TaskVectorStoreConfig {

    @Resource
    private TaskDocumentLoader taskDocumentLoader;

    @Resource
    private MyTokenTextSplitter myTokenTextSplitter;

    @Bean
    VectorStore taskVectorStore(EmbeddingModel embeddingModel) {
        SimpleVectorStore vectorStore = SimpleVectorStore.builder(embeddingModel).build();
        List<Document> documents = taskDocumentLoader.loadMarkdowns();
        List<Document> splitDocuments = myTokenTextSplitter.splitCustomized(documents);
        try {
            vectorStore.add(splitDocuments);
        } catch (RuntimeException e) {
            // Keep local development startable when the DashScope key is still a placeholder.
            // RAG endpoints will work after configuring a real embedding model key.
        }
        return vectorStore;
    }
}
