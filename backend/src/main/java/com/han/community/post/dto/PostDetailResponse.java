package com.han.community.post.dto;

import com.han.community.channel.dto.ChannelResponse;
import com.han.community.post.entity.ReactionType;
import com.han.community.user.dto.AuthorResponse;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class PostDetailResponse {

    private Long id;
    private String title;
    private String content;

    private AuthorResponse authorInfo;
    private ChannelResponse channelInfo;

    private int viewCount;
    private int likeCount;
    private int dislikeCount;
    private int commentCount;

    private ReactionType reactionType;
    private boolean bookmarked;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private boolean canEdit;
    private boolean canDelete;
}
