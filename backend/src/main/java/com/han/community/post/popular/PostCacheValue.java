package com.han.community.post.popular;

import java.time.LocalDateTime;

public record PostCacheValue(
        Long id,
        String title,
        int viewCount,
        int likeCount,
        int dislikeCount,
        int commentCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long userId,
        String username
) {
    public record FixedPart(
            Long id,
            String title,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            Long userId,
            String username
    ) {}

    static FixedPart from(PostCacheValue p) {
        return new FixedPart(p.id(), p.title(), p.createdAt(), p.updatedAt(), p.userId(), p.username());
    }
}