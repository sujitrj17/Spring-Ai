package com.example.aihello.controllers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.util.List;

@RestController
public class RagAdvancedController {
    private final ChatClient chatClient;

    public RagAdvancedController(ChatClient.Builder builder, EmbeddingModel embeddingModel,
                                 @Value("classpath:pdfs/hr/*.pdf") Resource[] pdfs) {
        var store = SimpleVectorStore.builder(embeddingModel).build();
        var file = new File("vector-store.json");

        if (file.exists()) {
            store.load(file);
        } else {
            var splitter = TokenTextSplitter.builder().withChunkSize(300).build();
            for (Resource pdf : pdfs) {
                store.add(splitter.apply(new PagePdfDocumentReader(pdf).get()));
                System.out.println("Loaded " + pdf.getFilename());
            }
            store.save(file);
        }

        this.chatClient = builder
                .defaultAdvisors(QuestionAnswerAdvisor.builder(store)
                        .searchRequest(SearchRequest.builder().topK(3).build())
                        .promptTemplate(new PromptTemplate("""
                                Notes:
                                {question_answer_context}

                                Using the notes above, answer this question: {query} and keep answer short no extra details
                                """))
                        .build())
                .build();
    }

    public record RagAnswer(String answer, List<String> sources) {
    }

    @GetMapping("/rag2")
    public RagAnswer ask(@RequestParam String question) {
        var response = chatClient.prompt().user(question).call().chatResponse();
        List<Document> docs = response.getMetadata().get(QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS);
        var sources = docs.stream()
                .map(d -> d.getMetadata().get("file_name") + " page " + d.getMetadata().get("page_number"))
                .distinct()
                .toList();
        return new RagAnswer(response.getResult().getOutput().getText(), sources);
    }
}
