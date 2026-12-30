package com.repospec.community.controller;

import com.repospec.community.dto.Message;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @GetMapping("/message")
    public void handleMessage(Message message)
    {
        System.out.println("The User"+message.getUser()+message.getMessage());
        messagingTemplate.convertAndSend("/topic/message",message);
    }
}
