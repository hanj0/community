package com.han.community.post.service;

import com.han.community.post.dto.PostDetailResponse;
import com.han.community.post.popular.PopularPostRedisRepository;
import com.han.community.post.viewcount.ViewCountIncrementer;
import com.han.community.post.viewcount.ViewCountRedisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PostFacade {

    private final PostService postService;
    private final ViewCountRedisRepository viewCountRedisRepository;
    private final ViewCountIncrementer viewCountIncrementer;

    public PostDetailResponse viewPost(Long postId, Long userId, String dedupKey) {

        boolean firstView = viewCountRedisRepository.setIfFirst(postId, dedupKey);

        PostDetailResponse response = postService.getDetail(postId, userId);
        if(firstView) viewCountIncrementer.increment(postId);

        return response;
    }
}
