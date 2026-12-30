package com.repospec.community.controller;

import com.repospec.community.dto.MessageResponse;
import com.repospec.community.dto.SendMessageRequest;
import com.repospec.community.service.CommunityMessageService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;
import java.util.UUID;

@Controller
public class CommunityChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final CommunityMessageService communityMessageService;

    public CommunityChatController(SimpMessagingTemplate messagingTemplate, CommunityMessageService communityMessageService) {
        this.messagingTemplate = messagingTemplate;
        this.communityMessageService = communityMessageService;
    }

    @MessageMapping("/community/send")
    public void sendMessage(SendMessageRequest request, @AuthenticationPrincipal Jwt jwt)
    {
        UUID userId = UUID.fromString(jwt.getSubject());
        MessageResponse savedMessage = communityMessageService.saveMessage(userId,request);
        messagingTemplate.convertAndSend("/topic/community",savedMessage);
    }
}
