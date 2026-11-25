package com.han.community.post.dto;

import com.han.community.post.entity.Post;
import com.han.community.user.dto.AuthorResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class PostSummaryResponse {

    private Long id;
    private String title;
    private String content;
    private AuthorResponse authorInfo;
    private int viewCount;
    private int likeCount;
    private int dislikeCount;
    private int commentCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static PostSummaryResponse from(Post post) {
        return new PostSummaryResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                AuthorResponse.from(post.getUser()),
                post.getViewCount(),
                post.getLikeCount(),
                post.getDislikeCount(),
                post.getCommentCount(),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}
