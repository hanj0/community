package com.han.community.post.popular;

import java.time.LocalDateTime;

public record PopularCandidate(
        Long id,
        int viewCount,
        int likeCount,
        int dislikeCount,
        int commentCount,
        LocalDateTime createdAt
) {}
