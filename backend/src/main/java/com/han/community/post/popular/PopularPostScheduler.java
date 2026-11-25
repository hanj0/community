package com.han.community.post.popular;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PopularPostScheduler {

    private final PopularPostService service;

    private static final long POPULAR_DELAY = 3 * 60 * 1000L;

    @Scheduled(fixedDelay = POPULAR_DELAY)
    public void rank() {

        service.savePopularListAndCache();
    }
}
