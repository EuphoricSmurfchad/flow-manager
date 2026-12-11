package com.smurfchad.flow_manager.consumer;

import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.smurfchad.flow_manager.config.KafkaConfig;
import com.smurfchad.flow_manager.event.FileConversionFailEvent;
import com.smurfchad.flow_manager.event.FileConversionSuccessEvent;

@Component
@KafkaListener(topics = KafkaConfig.FILE_CONVERSION_RESPONSE_TOPIC)
public class FileConversionResponseListener {

    @KafkaHandler
    public void handleFileConversionSuccessEvent(FileConversionSuccessEvent fileConversionSuccessEvent){

    }

    @KafkaHandler
    public void handleFileConversionFailEvent(FileConversionFailEvent fileConversionFailEvent){

    }

}
