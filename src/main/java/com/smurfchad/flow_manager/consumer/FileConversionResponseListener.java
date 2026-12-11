package com.smurfchad.flow_manager.consumer;

import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.smurfchad.flow_manager.config.KafkaConfig;
import com.smurfchad.flow_manager.event.FileConversionFailEvent;
import com.smurfchad.flow_manager.event.FileConversionSuccessEvent;
import com.smurfchad.flow_manager.service.FileResponseService;


import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@KafkaListener(topics = KafkaConfig.FILE_CONVERSION_RESPONSE_TOPIC)
public class FileConversionResponseListener {
    
    private final FileResponseService fileResponseService;

    @KafkaHandler
    public void handleFileConversionSuccessEvent(FileConversionSuccessEvent fileConversionSuccessEvent){
        fileResponseService.updateFileEntitySuccessEvent(
            fileConversionSuccessEvent.eventId(),
            fileConversionSuccessEvent.url()
        );
    }

    @KafkaHandler
    public void handleFileConversionFailEvent(FileConversionFailEvent fileConversionFailEvent){
        fileResponseService.updateFileEntityFailEvent(
            fileConversionFailEvent.eventId()
        );
    }

}
