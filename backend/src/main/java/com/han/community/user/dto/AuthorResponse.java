package com.han.community.user.dto;

import com.han.community.user.entity.User;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthorResponse {

    private Long id;
    private String username;

    public static AuthorResponse from(User user) {
        return AuthorResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .build();
    }
}
