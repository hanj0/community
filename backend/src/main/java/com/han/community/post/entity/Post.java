package com.han.community.post.entity;

import com.han.community.channel.entity.Channel;
import com.han.community.global.entity.BaseSoftDeleteEntity;
import com.han.community.post.dto.PostUpdateRequest;
import com.han.community.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Getter
@SQLRestriction("deleted_at IS NULL")
public class Post extends BaseSoftDeleteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "channel_id")
    private Channel channel;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    private String title;
    @Column(columnDefinition = "TEXT")
    private String content;
    private int viewCount;
    private int likeCount;
    private int dislikeCount;
    private int commentCount;

    protected Post() {}

    public void update(PostUpdateRequest requestDto) {
        this.title = requestDto.getTitle();
        this.content = requestDto.getContent();
    }

    public void delete() {
        softDelete();
    }

    // builder 패턴
    private Post(Builder builder) {
        this.channel = builder.channel;
        this.user = builder.user;
        this.title = builder.title;
        this.content = builder.content;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private Channel channel;
        private User user;
        private String title;
        private String content;

        public Builder channel(Channel channel) {
            this.channel = channel;
            return this;
        }
        public Builder user(User user) {
            this.user = user;
            return this;
        }
        public Builder title(String title) {
            this.title = title;
            return this;
        }
        public Builder content(String content) {
            this.content = content;
            return this;
        }
        public Post build() {
            return new Post(this);
        }
    }
}
