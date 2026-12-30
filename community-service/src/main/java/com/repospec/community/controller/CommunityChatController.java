package com.repospec.community.controller;

import com.repospec.community.dto.SendMessageRequest;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CommunityChatController {

    private final SimpMessagingTemplate messagingTemplate;

    public CommunityChatController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/community/send")
    public void sendMessage(SendMessageRequest request)
    {
        System.out.println("Recieved:"+request.getMessage());
        messagingTemplate.convertAndSend("/topic/community",request);
    }
}
