package com.han.community.post.popular;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class PopularScoreCalculator {

    public double calculate(PopularCandidate c, LocalDateTime now) {

        double score = c.viewCount() * 0.1
                + c.commentCount() * 3
                + c.likeCount() * 5
                - c.dislikeCount() * 5;

        double ageHours = Duration.between(c.createdAt(), now).toMinutes() / 60.0;

        return Math.max(score, 0) / Math.pow(ageHours + 2, 1.5);
    }
}
