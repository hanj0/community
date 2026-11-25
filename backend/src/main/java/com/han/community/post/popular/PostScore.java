package com.han.community.post.popular;

import java.time.LocalDateTime;

public record PostScore(
        Long id,
        double score,
        LocalDateTime createdAt
) {}
