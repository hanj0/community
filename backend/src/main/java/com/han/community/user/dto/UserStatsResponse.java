package com.han.community.user.dto;

import java.time.LocalDateTime;

public record UserStatsResponse(
        Long postCount,
        Long commentCount,
        LocalDateTime createdAt
) {
}
