package com.smurfchad.flow_manager.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.smurfchad.flow_manager.event.ClearCacheEvent;
import com.smurfchad.flow_manager.util.ClearCacheUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClearCacheListener {

    private final ClearCacheUtil clearCacheUtil;

    @KafkaListener(topics = "${app.kafka.topics.clear-cache-topic}")
    public void handleClearCacheEvent(ClearCacheEvent event) {
        clearCacheUtil.clear(event);
        log.info("Очищен кэш по ключу {}", event.login());
    }
}
