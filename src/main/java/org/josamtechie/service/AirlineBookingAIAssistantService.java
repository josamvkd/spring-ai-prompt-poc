package org.josamtechie.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class AirlineBookingAIAssistantService
{
    private final ChatClient chatClient;

    public AirlineBookingAIAssistantService(ChatClient chatClient)
    {
        this.chatClient = chatClient;
    }

    @Value("classpath:prompts/airline_booking_system_template.st")
    private Resource airlineBookingSystemPrompt;
    @Value("classpath:prompts/airline_booking_user_template.st")
    private Resource airlineBookingUserPrompt;

    public String assistWithBooking(String customerName, String orderId, String customerMessage)
    {
        return chatClient
                .prompt()
                .system(airlineBookingSystemPrompt)
                .user(promptUserSpec -> promptUserSpec.text(airlineBookingUserPrompt)
                        .param("customerName", customerName)
                        .param("orderId", orderId)
                        .param("customerMessage", customerMessage))
                .call().content();
    }
    @Value("classpath:prompts/airline_booking_system_policy.st")
    private Resource airlineBookingSystemPolicy;

    public String bookingAIAssistance(String customerName, String orderId, String customerMessage)
    {
        return chatClient
                .prompt()
                .system(airlineBookingSystemPolicy)
                .user(promptUserSpec -> promptUserSpec.text(airlineBookingUserPrompt)
                        .param("customerName", customerName)
                        .param("orderId", orderId)
                        .param("customerMessage", customerMessage))
                .call().content();
    }
}
