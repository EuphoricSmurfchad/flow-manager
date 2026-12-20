package com.smurfchad.flow_manager.consumer;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.smurfchad.flow_manager.event.ClearCacheEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClearCacheListener {

    private final CacheManager cacheManager;

    @KafkaListener(topics = "clear-cache-topic")
    public void handleClearCacheEvent(ClearCacheEvent event){
        Cache cache = cacheManager.getCache("users");
        if (cache != null){
            cache.evictIfPresent(event.login().trim().toLowerCase());
        }
    }

}
