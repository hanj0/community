package com.han.community.post.popular;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class PostCacheConverter {

    private final ObjectMapper objectMapper;

    private static final String FIELD_TITLE = "title";
    private static final String FIELD_VIEWCOUNT = "viewCount";
    private static final String FIELD_LIKECOUNT = "likeCount";
    private static final String FIELD_DISLIKECOUNT = "dislikeCount";
    private static final String FIELD_COMMENTCOUNT = "commentCount";
    private static final String FIELD_CREATEDAT = "createdAt";
    private static final String FIELD_UPDATEDAT = "updatedAt";
    private static final String FIELD_USERID = "userId";
    private static final String FIELD_USERNAME = "username";

    public Map<String, String> toMap(PostCacheValue v) {

        return Map.of(
                FIELD_TITLE, v.title(),
                FIELD_VIEWCOUNT, String.valueOf(v.viewCount()),
                FIELD_LIKECOUNT, String.valueOf(v.likeCount()),
                FIELD_DISLIKECOUNT, String.valueOf(v.dislikeCount()),
                FIELD_COMMENTCOUNT, String.valueOf(v.commentCount()),
                FIELD_CREATEDAT, v.createdAt().toString(),
                FIELD_UPDATEDAT, v.updatedAt().toString(),
                FIELD_USERID, v.userId().toString(),
                FIELD_USERNAME, v.username()
        );
    }

    public PostCacheValue toValue(Long id, Map<String, String> m) {

        return new PostCacheValue(
                id,
                m.get(FIELD_TITLE),
                Integer.parseInt(m.get(FIELD_VIEWCOUNT)),
                Integer.parseInt(m.get(FIELD_LIKECOUNT)),
                Integer.parseInt(m.get(FIELD_DISLIKECOUNT)),
                Integer.parseInt(m.get(FIELD_COMMENTCOUNT)),
                LocalDateTime.parse(m.get(FIELD_CREATEDAT)),
                LocalDateTime.parse(m.get(FIELD_UPDATEDAT)),
                Long.parseLong(m.get(FIELD_USERID)),
                m.get(FIELD_USERNAME)
        );
    }

    public String serialize(PostCacheValue.FixedPart value) {

        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("캐시 직렬화 실패: " + value.id(), e);
        }
    }

    public PostCacheValue.FixedPart deserialize(String json) {

        try {
            return objectMapper.readValue(json, PostCacheValue.FixedPart.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("캐시 역직렬화 실패", e);
        }
    }

}
