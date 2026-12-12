package com.smurfchad.flow_manager.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.smurfchad.flow_manager.config.KafkaConfig;
import com.smurfchad.flow_manager.event.FileConversionResponseEvent;
import com.smurfchad.flow_manager.service.FileResponseService;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class FileConversionResponseListener {
    
    private final FileResponseService fileResponseService;

    @KafkaListener(topics = KafkaConfig.FILE_CONVERSION_RESPONSE_TOPIC)
    public void handleFileConversionResponseEvent(FileConversionResponseEvent event){
        log.info("Получен ответный ивент");
        fileResponseService.updateFileEntitySuccessEvent(
            event.eventId(),
            event.url(),
            event.isDone()
        );
    }


}
