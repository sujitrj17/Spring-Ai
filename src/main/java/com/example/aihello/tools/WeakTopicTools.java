package com.example.aihello.tools;

import java.util.LinkedHashSet;
import java.util.Set;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class WeakTopicTools {

    private final Set<String> topics = new LinkedHashSet<>();

    @Tool(description = "Save a Java topic to the user's study practice topics list")
    public String saveWeakTopic(@ToolParam(description = "Java topic name") String topic) {
        System.out.println("TOOL saveWeakTopic: " + topic);
        topics.add(topic);
        return "Saved " + topic;
    }

    @Tool(description = "List the Java topics the user is weak in")
    public String listWeakTopics() {
        System.out.println("TOOL listWeakTopics");
        return topics.isEmpty() ? "No topics saved" : String.join(", ", topics);
    }
}