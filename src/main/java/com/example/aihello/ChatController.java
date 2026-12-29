package com.example.aihello;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ai")
public class ChatController {

    private final ChatClient chatClient;
    String prompt2 = """
            Give one Java interview question on {topic}, a short answer and two follow-up questions.
            """;
    String prompt1 = """
            Ask and answer one question on {topic} for {years} years of experience.
                                Reply with only the answer, in under 80 words. No introduction, explanation or code unless asked.
                                5 points answers.
            """;

    public ChatController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/prompt")
    public String ask(@RequestParam("string") String prompt) {
        System.out.println(prompt);
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    public record InterviewQuestion(String question, String answer, List<String> followups){}

    @GetMapping("/interview")
    public InterviewQuestion interview(@RequestParam String topic, @RequestParam(defaultValue = "10") int years) {
      return chatClient.prompt()
                .user(u -> u.text(prompt2)
                        .param("topic", topic)
                        .param("years", years)
                ).call().entity(InterviewQuestion.class, ChatClient.EntityParamSpec::useProviderStructuredOutput);
//        System.out.println("Chat response = "+chatResponse);
    }

}
