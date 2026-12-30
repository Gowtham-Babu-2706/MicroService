package com.repospec.community.service;

import com.repospec.community.dataaccess.CommunityMessageDataAccess;
import com.repospec.community.dto.MessageResponse;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Service;

@Service
public class CommunityMessageService {
    private final CommunityMessageDataAccess communityMessageDataAccess;

    public CommunityMessageService(CommunityMessageDataAccess communityMessageDataAccess) {
        this.communityMessageDataAccess = communityMessageDataAccess;
    }

    public MessageResponse saveMessage()
}
