package com.jansamadhan.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class CacheRefreshJob {

    private final CacheManager cacheManager;

    @Scheduled(fixedRate = 600000) // 10 minutes
    public void refreshDashboardCaches() {
        log.info("Evicting dashboard caches...");
        if(cacheManager.getCache("dashboards") != null) {
            cacheManager.getCache("dashboards").clear();
        }
    }
}
