package com.han.community.post.dto;

import lombok.Getter;

@Getter
public class PostCreateRequest {

    private Long channelId;
    private String title;
    private String content;
}
