package com.han.community.post.service;

import com.han.community.post.dto.PostDetailResponse;
import com.han.community.post.dto.PostSummaryResponse;
import com.han.community.post.dto.PostUpdateRequest;
import com.han.community.post.popular.PopularPostRedisRepository;
import com.han.community.post.viewcount.ViewCountIncrementer;
import com.han.community.post.viewcount.ViewCountRedisRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PostFacade {

    private final PostService postService;
    private final ViewCountRedisRepository viewCountRedisRepository;
    private final ViewCountIncrementer viewCountIncrementer;
    private final PopularPostRedisRepository redisRepository;

    public PostDetailResponse viewPost(Long postId, Long userId, String dedupKey) {

        boolean firstView = viewCountRedisRepository.setIfFirst(postId, dedupKey);

        PostDetailResponse response = postService.getDetail(postId, userId);
        if(firstView) viewCountIncrementer.increment(postId);

        return response;
    }

    public PostSummaryResponse update(Long postId, PostUpdateRequest requestDto, Long userId) {

        PostSummaryResponse response = postService.updatePost(postId, requestDto, userId);
        redisRepository.evictOnUpdate(postId);

        return response;
    }

    public void delete(Long postId, Long userId) {

        postService.deletePost(postId, userId);
        redisRepository.evictOnDelete(postId);
    }
}
