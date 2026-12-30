package com.example.aihello.controllers;

import com.example.aihello.tools.WeakTopicTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ToolsController {

    private final ChatClient chatClient;
    private final WeakTopicTools tools;

    public ToolsController(ChatClient.Builder builder, WeakTopicTools tools) {
        this.chatClient = builder
                .defaultSystem("""
                        You are a Java study assistant. A "weak topic" is a Java subject the user wants to practise.
                                            Saving it is safe and expected. Use saveWeakTopic tool when asked to save one,
                                            and tool listWeakTopics when asked to list them.
                        """)
                .build();
        this.tools = tools;
    }

    @GetMapping("/coach")
    public String coach(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .tools(tools)
                .call()
                .content();
    }
}