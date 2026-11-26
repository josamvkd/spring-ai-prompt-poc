package org.josamtechie.controller;

import org.josamtechie.service.AirlineBookingAIAssistantService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/airline-booking")
public class AirlineBookingAIAssistantController
{

    private final AirlineBookingAIAssistantService service;

    public AirlineBookingAIAssistantController(AirlineBookingAIAssistantService service)
    {
        this.service = service;
    }

    @GetMapping("/assist")
    public String assistWithBooking(@RequestParam String customerName, @RequestParam String orderId, @RequestParam String customerMessage)
    {
        return service.assistWithBooking(customerName, orderId, customerMessage);
    }

    @GetMapping("/booking-ai-assistance")
    public String bookingAIAssistance(@RequestParam String customerName, @RequestParam String orderId, @RequestParam String customerMessage)
    {
        return service.bookingAIAssistance(customerName, orderId, customerMessage);
    }
}
