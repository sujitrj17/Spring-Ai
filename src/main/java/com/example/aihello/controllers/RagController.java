package com.example.aihello.controllers;


import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RagController {

    private final ChatClient chatClient;
    private final SimpleVectorStore store;

    public RagController(ChatClient.Builder builder, EmbeddingModel embeddingModel,
                         @Value("classpath:notes.txt") Resource notes) throws IOException {
        this.store = SimpleVectorStore.builder(embeddingModel).build();

        this.store.add(List.of(new Document(notes.getContentAsString(StandardCharsets.UTF_8))));
        this.chatClient = builder
                .defaultAdvisors(QuestionAnswerAdvisor
                        .builder(store)
                        .promptTemplate(new PromptTemplate("""
                        Notes:
                        {question_answer_context}

                        Using the notes above, answer this question: {query}
                        """))
                        .build())
                .build();

    }

    @GetMapping("/rag")
    public String ask(@RequestParam String question) {
        store.similaritySearch(question).forEach(d -> System.out.println("FOUND: " + d.getText()));
        return chatClient.prompt().user(question).call().content();
    }
}