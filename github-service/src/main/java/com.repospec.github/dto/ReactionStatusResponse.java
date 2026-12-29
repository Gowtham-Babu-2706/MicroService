package com.repospec.github.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReactionStatusResponse {
    private long likesCount;
    private long dislikesCount;
    private boolean liked;
    private boolean disliked;
    private String userReaction;
}
