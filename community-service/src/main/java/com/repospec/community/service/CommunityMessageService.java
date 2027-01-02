
package com.repospec.community.service;

import com.repospec.community.dataaccess.CommunityMessageDataAccess;
import com.repospec.community.dto.MessageResponse;
import com.repospec.community.dto.SendMessageRequest;
import com.repospec.community.entity.CommunityMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class CommunityMessageService {

    private final CommunityMessageDataAccess communityMessageDataAccess;

    public CommunityMessageService(
            CommunityMessageDataAccess communityMessageDataAccess) {
        this.communityMessageDataAccess = communityMessageDataAccess;
    }

    private MessageResponse toResponse(CommunityMessage msg) {
        return new MessageResponse(
                msg.getId(),
                msg.getUserId(),
                msg.getUsername(),
                msg.getContent(),
                msg.getCreatedAt()
        );
    }

    public List<MessageResponse> getRecentMessages() {

        List<CommunityMessage> recent = new ArrayList<>(
                communityMessageDataAccess.findTop50ByOrderByCreatedAtDesc()
        );

        Collections.reverse(recent);

        return recent.stream()
                .map(this::toResponse)
                .toList();
    }

    public MessageResponse saveMessage(
            UUID userId,
            SendMessageRequest request,
            String username) {

        if (request == null ||
                request.getContent() == null ||
                request.getContent().isBlank()) {
            throw new IllegalArgumentException("Message Cannot Be Empty");
        }

        if (request.getContent().length() > 2000) {
            throw new IllegalArgumentException("Message is too Long");
        }

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }

        CommunityMessage msg = new CommunityMessage();

        msg.setContent(request.getContent().trim());
        msg.setUserId(userId);
        msg.setUsername(username);

        CommunityMessage savedMessage =
                communityMessageDataAccess.save(msg);

        return toResponse(savedMessage);
    }
}
