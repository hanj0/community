package com.han.community.user.controller;

import com.han.community.global.dto.PageResponse;
import com.han.community.global.dto.SuccessResponse;
import com.han.community.post.dto.PostSummaryResponse;
import com.han.community.user.dto.UserMyCommentResponse;
import com.han.community.user.dto.UserStatsResponse;
import com.han.community.user.entity.User;
import com.han.community.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me/stats")
    public ResponseEntity<SuccessResponse<UserStatsResponse>> getStats(@AuthenticationPrincipal User user) {

        UserStatsResponse response = userService.getStats(user.getId());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(SuccessResponse.of(response));
    }

    @GetMapping("/me/posts")
    public ResponseEntity<PageResponse<PostSummaryResponse>> getMyPosts(
            @PageableDefault Pageable pageable,
            @AuthenticationPrincipal User user) {

        Page<PostSummaryResponse> response = userService.getMyPosts(user.getId(), pageable);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(PageResponse.of(response));
    }

    @GetMapping("/me/comments")
    public ResponseEntity<PageResponse<UserMyCommentResponse>> getMyComments(
            @PageableDefault Pageable pageable,
            @AuthenticationPrincipal User user) {

        Page<UserMyCommentResponse> response = userService.getMyComments(user.getId(), pageable);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(PageResponse.of(response));
    }

    @GetMapping("/me/bookmarks")
    public ResponseEntity<PageResponse<PostSummaryResponse>> getMyBookmarks(
            @PageableDefault Pageable pageable,
            @AuthenticationPrincipal User user) {

        Page<PostSummaryResponse> response = userService.getMyBookmarks(user.getId(), pageable);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(PageResponse.of(response));
    }
}
