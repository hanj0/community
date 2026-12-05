package com.han.community.post.repository;

import com.han.community.post.entity.Post;
import com.han.community.post.popular.PopularCandidate;
import com.han.community.post.popular.PostCacheValue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {

    @Query("""
SELECT p FROM Post p
JOIN FETCH p.channel
JOIN FETCH p.user
WHERE p.id = :id
""")
    Optional<Post> findByIdWithDetails(@Param("id") Long id);

    @Query("""
SELECT p FROM Post p
JOIN FETCH p.channel
JOIN FETCH p.user
""")
    Page<Post> findAllWithChannelAndUser(Pageable pageable);

    @Query("""
SELECT p FROM Post p
JOIN FETCH p.user
WHERE p.channel.id = :channelId
""")
    Page<Post> findAllByChannelId(@Param("channelId")Long channelId, Pageable pageable);

    @Query("""
SELECT p FROM Post p
JOIN FETCH p.user u
WHERE p.title LIKE concat('%', :search, '%')
OR u.username LIKE concat('%', :search, '%')
""")
    Page<Post> findAllBySearch(@Param("search")String search, Pageable pageable);

    @Query("""
SELECT p FROM Post p
JOIN FETCH p.user u
WHERE (p.title LIKE concat('%', :search, '%')
OR u.username LIKE concat('%', :search, '%'))
AND p.channel.id = :channelId
""")
    Page<Post> findAllByChannelIdAndSearch(@Param("channelId")Long channelId, @Param("search")String search, Pageable pageable);

    @Query("""
SELECT p FROM Post p
JOIN FETCH p.channel
JOIN FETCH p.user
WHERE p.createdAt >= :from
ORDER BY (p.likeCount * 3 + p.commentCount * 2 + p.viewCount * 0.1 - p.dislikeCount * 2) DESC
""")
    Page<Post> findHotPosts(@Param("threshold")int threshold, @Param("from")LocalDateTime from, Pageable pageable);

    @Modifying
    @Query("UPDATE Post p SET p.viewCount = p.viewCount + 1 WHERE p.id = :id")
    void incrementViewCount(@Param("id")Long id);

    @Modifying
    @Query("UPDATE Post p SET p.commentCount = p.commentCount + 1 WHERE p.id = :id")
    void incrementCommentCount(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Post p SET p.commentCount = (SELECT COUNT(c) FROM Comment c WHERE c.post.id = :id) WHERE p.id = :id")
    void syncCommentCount(@Param("id") Long id);

    Page<Post> findByUserId(Long userId, Pageable pageable);


    @Modifying
    @Query("UPDATE Post p SET p.likeCount = p.likeCount - 1 WHERE p.id = :id")
    void decrementLikeCount(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Post p SET p.dislikeCount = p.dislikeCount - 1 WHERE p.id = :id")
    void decrementDislikeCount(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Post p SET p.likeCount = p.likeCount + 1 WHERE p.id = :id")
    void incrementLikeCount(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Post p SET p.dislikeCount = p.dislikeCount + 1 WHERE p.id = :id")
    void incrementDislikeCount(@Param("id") Long id);


    @Query("""
SELECT p
FROM Bookmark b
JOIN b.post p
WHERE b.user.id = :userId
""")
    Page<Post> findUserBookmarks(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT p.user.id FROM Post p WHERE p.id = :id")
    Long findUserIdById(@Param("id")Long id);

    @Query("""
SELECT p.id, p.viewCount, p.likeCount, p.dislikeCount, p.commentCount, p.createdAt
FROM Post p
WHERE p.createdAt >= :from
""")
    List<PopularCandidate> findRecentPosts(@Param("from") LocalDateTime from);

    @Query("""
SELECT p.id, p.title, p.viewCount, p.likeCount, p.dislikeCount, p.commentCount, p.createdAt, p.updatedAt, u.id, u.username
FROM Post p
JOIN p.user u
WHERE p.id IN :ids
""")
    List<PostCacheValue> findAllForCache(@Param("ids") List<Long> ids);

    @Query("""
SELECT p.id, p.title, p.viewCount, p.likeCount, p.dislikeCount, p.commentCount, p.createdAt, p.updatedAt, u.id, u.username
FROM Post p
JOIN p.user u
WHERE p.id = :id
""")
    Optional<PostCacheValue> findSummaryById(@Param("id")Long id);

    @Query("""
SELECT p.id, p.viewCount, p.likeCount, p.dislikeCount, p.commentCount, p.createdAt
FROM Post p
ORDER BY p.id DESC
""")
    List<PopularCandidate> findLastestPosts(Pageable pageable);
}
