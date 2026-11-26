package org.josamtechie.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIChatClientConfiguration
{

    @Bean
    public ChatClient openAIChatClient(OpenAiChatModel openAiChatModel)
    {
        return ChatClient.builder(openAiChatModel).build();
    }
}
