package com.han.community.post.popular;

import com.han.community.user.dto.UserDto;

import java.time.LocalDateTime;

public record PopularPostResponse(
        Long id,
        String title,
        int viewCount,
        int likeCount,
        int commentCount,
        LocalDateTime createdAt,
        Long userId,
        String username
) {
    static PopularPostResponse from(PostCacheValue v) {
        return new PopularPostResponse(
                v.id(),
                v.title(),
                v.viewCount(),
                v.likeCount(),
                v.commentCount(),
                v.createdAt(),
                v.userId(),
                v.username()
        );
    }
}
