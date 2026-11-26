package org.josamtechie.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class MessageRoleService
{

    private final ChatClient chatClient;

    public MessageRoleService(ChatClient chatClient)
    {
        this.chatClient = chatClient;
    }

    public String guideUser(String message)
    {
        return chatClient
                .prompt()
                .system("""
                        You are a tech assistant give best answers to the student 
                        and make sure your answer will be to the point.""")
                .user(message)
                .call().content();
    }


    public String guideUser2(String topic, String level, Integer point)
    {
        return chatClient
                .prompt()
                .system("""
                        You are a tech assistant give best answers to the student 
                        and make sure your answer will be to the point.""")
                .user("Explain me " + topic + " in " + level + " level with" + point + " points")
                .call().content();
    }
}
