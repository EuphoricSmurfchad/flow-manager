package com.smurfchad.flow_manager.util;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import com.smurfchad.flow_manager.event.ClearCacheEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class ClearCacheUtil {

    private final CacheManager cacheManager;

    public void clear(ClearCacheEvent event){
        Cache cache = cacheManager.getCache("users");
        if (cache != null) {
            log.info("Чистим кэш по ключу {}", event.login());
            cache.evictIfPresent(normalize(event.login()));
        }
    }

    private String normalize(String key){
        return key.trim().toLowerCase();
    }

}
