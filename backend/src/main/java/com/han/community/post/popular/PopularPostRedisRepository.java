package com.han.community.post.popular;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.StringRedisConnection;
import org.springframework.data.redis.core.*;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Slf4j
public class PopularPostRedisRepository {

    private final StringRedisTemplate redis;
    private final PostCacheConverter converter;

    private static final String POPULAR_SET = "post:popular";
    private static final String POPULAR_SET_TMP = "post:popular:tmp";
    private static final Duration POPULAR_TTL = Duration.ofMinutes(5);
    private static final String POST_PREFIX = "post:";
    private static final String SUMMARY_SUFFIX = ":summary";
    private static final Duration SUMMARY_TTL_DURATION = Duration.ofMinutes(5);
    private static final long SUMMARY_TTL_LONG = 5 * 60L;

    private static final int POPULAR_LIST_SIZE = 10;

    private final AtomicLong lastWarnedAt = new AtomicLong(0);
    private static final long WARN_DELAY = 60_000;

    public void addListAtZSet(List<PostScore> list) {

        if(list == null) return;

        redis.delete(POPULAR_SET_TMP);

        Set<ZSetOperations.TypedTuple<String>> tuples = list.stream()
                .map(p -> ZSetOperations.TypedTuple.of(p.id().toString(), p.score()))
                .collect(Collectors.toSet());

        redis.opsForZSet().add(POPULAR_SET_TMP, tuples);
        redis.expire(POPULAR_SET_TMP, POPULAR_TTL);
        redis.rename(POPULAR_SET_TMP, POPULAR_SET);
    }

    public void savePopularList(List<PostCacheValue> list) {

        if(list == null) return;

        redis.executePipelined((RedisCallback<Void>)conn -> {

            StringRedisConnection c = (StringRedisConnection) conn;

            for(PostCacheValue v : list) {
                c.hMSet(
                        POST_PREFIX + v.id() + SUMMARY_SUFFIX,
                        converter.toMap(v)
                );
                c.expire(POST_PREFIX + v.id() + SUMMARY_SUFFIX, SUMMARY_TTL_LONG);
            }

            return null;
        });
    }

    public void saveSummary(PostCacheValue v) {

        redis.opsForHash().putAll(hashKey(v.id()), converter.toMap(v));
        redis.expire(hashKey(v.id()), SUMMARY_TTL_DURATION);
    }

    public List<Long> findPopularPostIds() {

        List<Long> ids = new ArrayList<>();
        Set<String> zset = redis.opsForZSet().reverseRange(POPULAR_SET, 0, POPULAR_LIST_SIZE - 1);

        if(zset == null || zset.isEmpty()) {
            warnEmptyZset();
            return null;
        }

        for(String member : zset) {
            ids.add(Long.valueOf(member));
        }

        return ids;
    }

    public List<Object> findPopularPostsSummary(List<Long> ids) {

        // zset이 없을경우 null이 전달됨 -> 빈 리스트 반환
        if(ids == null) return new ArrayList<>();

        List<Object> mapList = redis.executePipelined((RedisCallback<Void>)conn -> {
            StringRedisConnection c = (StringRedisConnection) conn;
            for(Long id : ids) c.hGetAll(POST_PREFIX + id + SUMMARY_SUFFIX);
            return null;
        });

        return mapList;
    }

    public void evictOnUpdate(Long postId) {

        try {
            redis.delete(POST_PREFIX + postId + SUMMARY_SUFFIX);
        } catch(Exception e) {
            log.warn("[PopularPostRedisRepository.evictOnUpdate] 인기글 캐시 삭제 실패 postId={}", postId, e);
        }
    }

    public void evictOnDelete(Long postId) {

        try {
            redis.opsForZSet().remove(POPULAR_SET, postId.toString());
            redis.delete(POST_PREFIX + postId + SUMMARY_SUFFIX);
        } catch(Exception e) {
            log.warn("[PopularPostRedisRepository.evictOnDelete] 인기글 캐시 삭제 실패 postId={}", postId, e);
        }
    }

    public void evictFromRanking(Long postId) {

        try {
            redis.opsForZSet().remove(POPULAR_SET, postId.toString());
        } catch (Exception e) {
            log.warn("[PopularPostRedisRepository.evictFromRanking] 인기글 캐시 삭제 실패 postId={}", postId, e);
        }
    }

    private void warnEmptyZset() {

        long now = System.currentTimeMillis();
        long last = lastWarnedAt.get();

        if(now - last >= WARN_DELAY && lastWarnedAt.compareAndSet(last, now)) {
            log.warn("[PopularPostRedisRepository.warnEmptyZset] 인기글 zset 비어있거나 존재하지않음");
        }
    }

    private String hashKey(Long postId) {
        return POST_PREFIX + postId + SUMMARY_SUFFIX;
    }



    private static final String COUNTER_SUFFIX = ":counters";
    private static final String HASH_VIEW_COUNT = "viewCount";
    private static final String HASH_COMMENT_COUNT = "commentCount";
    private static final String HASH_LIKE_COUNT = "likeCount";
    /**
     * 목록중 고정값은 json, 가변값은 hash로 저장
     * ttl을 다르게 설정할수 있고, 중첩구조 자연스럽다는 장점
     * @param list
     */
    public void savePopularList_V1(List<PostCacheValue> list) {

        if(list == null) return;

        redis.executePipelined((RedisCallback<Void>)conn -> {

            StringRedisConnection c = (StringRedisConnection) conn;

            for(PostCacheValue v : list) {
                c.hMSet(
                        POST_PREFIX + v.id() + COUNTER_SUFFIX,
                        Map.of(
                                HASH_VIEW_COUNT, String.valueOf(v.viewCount()),
                                HASH_COMMENT_COUNT, String.valueOf(v.commentCount()),
                                HASH_LIKE_COUNT, String.valueOf(v.likeCount())
                        )
                );
                c.expire(POST_PREFIX + v.id() + COUNTER_SUFFIX, SUMMARY_TTL_LONG);

                c.set(
                        POST_PREFIX + v.id() + SUMMARY_SUFFIX,
                        converter.serialize(PostCacheValue.from(v))
                );
                c.expire(POST_PREFIX + v.id() + SUMMARY_SUFFIX, SUMMARY_TTL_LONG);
            }

            return null;
        });
    }

    /**
     * redis 통신비용을 테스트하기 위한 옛 메서드
     * @return
     */
    public String findPopularPostsSummary_v1() {

        List<Long> ids = findPopularPostIds();

        List<Object> jsonList = redis.executePipelined((RedisCallback<Void>)conn -> {
            StringRedisConnection c = (StringRedisConnection) conn;
            for(Long id : ids) c.get(POST_PREFIX + id + SUMMARY_SUFFIX);
            return null;
        });

        List<Object> mapList = redis.executePipelined((RedisCallback<Void>)conn -> {
            StringRedisConnection c = (StringRedisConnection) conn;
            for(Long id : ids) c.hGetAll(POST_PREFIX + id + COUNTER_SUFFIX);
            return null;
        });


        List<PostCacheValue.FixedPart> fixedList = jsonList.stream()
                .map(json -> converter.deserialize((String)json))
                .toList();

//        List<PostCacheValue> pcvList = IntStream.range(0, mapList.size())
//                .mapToObj(i -> converter.toValue(ids.get(i), castToMap(mapList.get(i))))
//                .toList();

        return null;
    }
}
