
package com.repospec.community.controller;

import com.repospec.community.dto.MessageResponse;
import com.repospec.community.dto.SendMessageRequest;
import com.repospec.community.service.CommunityMessageService;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@Controller
public class CommunityChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final CommunityMessageService communityMessageService;

    public CommunityChatController(
            SimpMessagingTemplate messagingTemplate,
            CommunityMessageService communityMessageService) {
        this.messagingTemplate = messagingTemplate;
        this.communityMessageService = communityMessageService;
    }

    @MessageMapping("/community/send")
    public void sendMessage(SendMessageRequest request, Principal principal) {

        if (!(principal instanceof JwtAuthenticationToken authentication)) {
            throw new IllegalStateException("Authenticated user required");
        }

        Jwt jwt = authentication.getToken();

        UUID userId = UUID.fromString(jwt.getSubject());
        String username = jwt.getClaimAsString("username");

        MessageResponse savedMessage =
                communityMessageService.saveMessage(userId, request, username);

        messagingTemplate.convertAndSend("/topic/community", savedMessage);
    }

    @GetMapping("/api/v1/community/messages")
    @ResponseBody
    public ResponseEntity<List<MessageResponse>> getRecentMessages() {
        return ResponseEntity.ok(communityMessageService.getRecentMessages());
    }

    @PostMapping("/api/v1/community/messages")
    @ResponseBody
    public ResponseEntity<MessageResponse> postMessage(
            @RequestBody SendMessageRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());
        String username = jwt.getClaimAsString("username");

        MessageResponse savedMessage =
                communityMessageService.saveMessage(userId, request, username);

        messagingTemplate.convertAndSend("/topic/community", savedMessage);

        return ResponseEntity.ok(savedMessage);
    }

    @GetMapping("/internal/health")
    @ResponseBody
    public ResponseEntity<String> getHealth() {
        return ResponseEntity.ok("Community Service is Awake");
    }
}
