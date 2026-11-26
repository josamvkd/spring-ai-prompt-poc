package org.josamtechie.controller;

import org.josamtechie.service.MessageRoleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class OpenAIChatController
{
    private final MessageRoleService service;

    public OpenAIChatController(MessageRoleService service)
    {
        this.service = service;
    }

    @GetMapping("/chat")
    public String guideUser(@RequestParam String message){
        return service.guideUser(message);
    }

    @GetMapping("/guide")
    public String guideUser2(@RequestParam String topic, @RequestParam String level, @RequestParam Integer points)
    {
        return service.guideUser2(topic, level, points);
    }
}
