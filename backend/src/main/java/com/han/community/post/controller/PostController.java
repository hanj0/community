package com.han.community.post.controller;

import com.han.community.global.dto.PageResponse;
import com.han.community.global.dto.SuccessResponse;
import com.han.community.post.dto.*;
import com.han.community.post.popular.PopularPostService;
import com.han.community.post.service.PostService;
import com.han.community.post.viewcount.ViewCountRedisRepository;
import com.han.community.post.viewcount.ViewerIdResolver;
import com.han.community.user.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@Slf4j
public class PostController {

    private final PostService postService;
    private final ViewerIdResolver viewerIdResolver;
    private final ViewCountRedisRepository viewCountService;
    private final PopularPostService popularPostService;

    @GetMapping("/{id}")
    public ResponseEntity<SuccessResponse<PostDetailResponse>> getPostDetail(
            @PathVariable Long id,
            @AuthenticationPrincipal User user,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        Long userId = user == null ? null : user.getId();
        String viewerId = viewerIdResolver.resolve(httpRequest, httpResponse, userId);
        boolean firstView = viewCountService.setIfFirst(id, viewerId);

        PostDetailResponse response = postService.view(id, userId, firstView);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(SuccessResponse.of(response));
    }

    @PostMapping
    public ResponseEntity<SuccessResponse<PostSummaryResponse>> createPost(
            @RequestBody PostCreateRequest requestDto,
            @AuthenticationPrincipal User user) {

        PostSummaryResponse response = postService.create(requestDto, user.getId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SuccessResponse.of(response));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SuccessResponse<PostSummaryResponse>> updatePost(
            @PathVariable Long id,
            @RequestBody PostUpdateRequest requestDto,
            @AuthenticationPrincipal User user) {

        PostSummaryResponse response = postService.update(id, requestDto, user.getId());
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(SuccessResponse.of(response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id,
                                           @AuthenticationPrincipal User user) {

        postService.delete(id, user.getId());
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }

    @GetMapping
    public ResponseEntity<PageResponse<PostSummaryResponse>> getPostPage(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(defaultValue = "latest") String sort,
            @RequestParam(required = false) Long channelId,
            @RequestParam(required = false, defaultValue = "") String search) {

        Page<PostSummaryResponse> response = postService.getPostPage(channelId, search, sort, pageable);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(PageResponse.of(response));
    }

    @GetMapping("/hot_tmp")
    public ResponseEntity<PageResponse<PostSummaryResponse>> getHotPostPage(
            @RequestParam(defaultValue = "24h") String period,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<PostSummaryResponse> response = postService.getHotPostPage(period, pageable);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(PageResponse.of(response));
    }

    @GetMapping("/hot")
    public ResponseEntity<PageResponse<PostSummaryResponse>> getPopularPostPage(
            @RequestParam(defaultValue = "24h") String period,
            Pageable pageable) {

        List<PostSummaryResponse> response = popularPostService.getPopularList();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(PageResponse.of(new PageImpl<>(response, pageable, response.size())));
    }
}
