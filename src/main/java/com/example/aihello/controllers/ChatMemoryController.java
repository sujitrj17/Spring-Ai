package com.example.aihello.controllers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatMemoryController {
    /*Chat memory, so the model remembers earlier messages.
    We'll add it as a new controller, so /interview stays as it is.
    curl "http://localhost:8080/chat?message=My+favourite+topic+is+HashMap"
curl "http://localhost:8080/chat?message=What+is+my+favourite+topic"
curl "http://localhost:8080/chat?message=What+is+my+favourite+topic&sessionId=other"

The second call should recall HashMap. The third uses a new session, so it shouldn't know.

Every call needs a session ID, which keeps different conversations apart. With this setup the history should be held in memory, so restarting the app clears it
    */

    private final ChatClient chatClient;

    public ChatMemoryController(ChatClient.Builder builder, SessionService sessionService) {
        this.chatClient = builder
                .defaultSystem("You are a friendly Java interview coach. Keep replies short.")
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .build();
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String message,
                       @RequestParam(defaultValue = "demo") String sessionId) {
        return chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
    }
}
