package com.han.community.user.dto;

import java.time.LocalDateTime;

public record UserMyCommentResponse(
        Long id,
        String content,
        LocalDateTime createdAt,
        Long postId,
        String postTitle
) {
}
