package com.han.community.post.popular;

import com.han.community.post.dto.PostSummaryResponse;
import com.han.community.post.repository.PostRepository;
import com.han.community.user.dto.AuthorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PopularPostService {

    private final PostRepository postRepository;
    private final PopularScoreCalculator calculator;
    private final PopularPostRedisRepository redisRepository;

    private static final long RECENT_DAY = 3;
    private static final int POPULAR_POST_THRESHOLD = 50;

    public void savePopularListAndCache() {

        redisRepository.addListAtZSet(getPostScore());

        List<Long> ids = redisRepository.findPopularPostIds();
        List<PostCacheValue> cache = getPostCacheValue(ids);
        redisRepository.savePopularList(cache);
    }

    private List<PostScore> getPostScore() {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from = now.minusDays(RECENT_DAY);
        List<PopularCandidate> candidate = postRepository.findRecentPosts(from);

        if(candidate.isEmpty()) {
            candidate = postRepository.findLastestPosts(PageRequest.of(0, 500));
        }

        return candidate.stream()
                .map(c -> new PostScore(c.id(), calculator.calculate(c, now), c.createdAt()))
                .sorted(Comparator.comparingDouble(PostScore::score).reversed()
                        .thenComparing(PostScore::createdAt, Comparator.reverseOrder()))
                .limit(POPULAR_POST_THRESHOLD)
                .toList();
    }

    private List<PostCacheValue> getPostCacheValue(List<Long> ids) {

        if(ids == null || ids.isEmpty()) return null;
        return postRepository.findAllForCache(ids);
    }

    public List<PostSummaryResponse> getPopularList() {

        List<Long> popularIds = redisRepository.findPopularPostIds();
        List<PostSummaryResponse> list = redisRepository.findPopularPostsSummary(popularIds).stream()
                .map(v ->
                        new PostSummaryResponse(
                            v.id(),
                            v.title(),
                            "content",
                            AuthorResponse.builder().id(v.userId()).username(v.username()).build(),
                            v.viewCount(),
                            v.likeCount(),
                            0,
                            v.commentCount(),
                            v.createdAt(),
                            null
                        )
                )
                .toList();

        return list;

//        return redisRepository.findPopularPostsSummary(popularIds).stream()
//                .map(PopularPostResponse::from)
//                .toList();
    }
}
