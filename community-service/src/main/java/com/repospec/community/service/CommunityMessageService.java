package com.repospec.community.service;

import com.repospec.community.dataaccess.CommunityMessageDataAccess;
import com.repospec.community.dto.MessageResponse;
import com.repospec.community.dto.SendMessageRequest;
import com.repospec.community.entity.CommunityMessage;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CommunityMessageService {
    private final CommunityMessageDataAccess communityMessageDataAccess;

    public CommunityMessageService(CommunityMessageDataAccess communityMessageDataAccess) {
        this.communityMessageDataAccess = communityMessageDataAccess;
    }

    public MessageResponse saveMessage(UUID userId, SendMessageRequest request) {
        if(request.getContent()==null || request.getContent().isBlank())
        {
            throw new IllegalArgumentException("Message Cannot Be Empty");
        }
        if(request.getContent().length()>2000){
            throw new IllegalArgumentException("Message is too Long");
        }
        CommunityMessage msg = new CommunityMessage();
        msg.setContent(request.getContent().trim());
        msg.setUserId(userId);
        CommunityMessage savedMessage = communityMessageDataAccess.save(msg);
        return new MessageResponse(savedMessage.getId(),savedMessage.getUserId(),savedMessage.getContent(),savedMessage.getCreatedAt());
    }
}
