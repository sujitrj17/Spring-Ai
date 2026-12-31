package com.example.aihello.controllers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ai")
public class ChatController {

    private final ChatClient chatClient;
    String prompt2 = """
            Write one Java interview question on {topic}.
             question: the interview question.
             answer: the solution in two sentences, not a question.
             followup1 and followup2: two different follow-up questions. Do not leave them empty.
            """;
    String prompt1 = """
            Ask and answer one question on {topic} for {years} years of experience.
                                Reply with only the answer, in under 80 words. No introduction, explanation or code unless asked.
                                5 points answers.
            """;

    public ChatController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultAdvisors(new SimpleLoggerAdvisor())//inspect the exact prompt (including hidden JSON schema instructions) and print token/duration stats on the console,
                // use SimpleLoggerAdvisor alongside .chatResponse().
                .build();
    }

    @GetMapping("/prompt")
    public String ask(@RequestParam("string") String prompt) {
        System.out.println(prompt);
        return chatClient.prompt().user(prompt).call().content();
    }

    public record InterviewQuestion(String question, String answer, String followup1,String followup2) {
    }

    @GetMapping("/interview")
    public InterviewQuestion interview(@RequestParam String topic, @RequestParam(defaultValue = "10") int years) {
        ResponseEntity<ChatResponse, InterviewQuestion> responseEntity = chatClient.prompt()
                .user(u -> u
                        .text(prompt2)
                        .param("topic", topic)
                        .param("years", years))
                .call()
                .responseEntity(InterviewQuestion.class, ChatClient.EntityParamSpec::useProviderStructuredOutput);
        logMetadata(responseEntity.response());
        return responseEntity.entity();
//        System.out.println("Chat response = "+chatResponse);
    }

    // 1. Define your output structure
    public record MovieRecommendation(String title, int releaseYear, List<String> cast) {
    }

    // 2. Call in your controller
    @GetMapping("/movie")
    public MovieRecommendation suggestMovie(@RequestParam String genre) {
        ResponseEntity<ChatResponse, MovieRecommendation> responseEntity = chatClient
                .prompt()
                .user("Recommend one " + genre + " movie.")
                .call()
                .responseEntity(MovieRecommendation.class, ChatClient.EntityParamSpec::useProviderStructuredOutput);

        logMetadata(responseEntity.response());
        return responseEntity.entity();
    }

    private static void logMetadata(ChatResponse responseEntity) {
        Usage usage = responseEntity.getMetadata().getUsage();
        System.out.println("Prompt Tokens: " + usage.getPromptTokens());
        System.out.println("Generation Tokens: " + usage.getCompletionTokens());
        System.out.println("Total Tokens: " + usage.getTotalTokens());
        System.out.println("All Raw Metadata: " + responseEntity.getMetadata());
    }

}
