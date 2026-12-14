package com.smurfchad.flow_manager.producer;

import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import com.smurfchad.flow_manager.db.entity.Outbox;
import com.smurfchad.flow_manager.event.FileConversionEvent;

@Component
public class FileConversionRequestProducer {

    private final KafkaTemplate<Object, Object> kafkaTemplate;
    private final String topic;

    public FileConversionRequestProducer(KafkaTemplate<Object, Object> kafkaTemplate,
            @Value("${app.kafka.topics.file-conversion-request}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public CompletableFuture<SendResult<Object, Object>> send(Outbox outbox) {
        FileConversionEvent fileConversionEvent = new FileConversionEvent(
                outbox.getEventId(),
                outbox.getUrl());
        return kafkaTemplate.send(topic, fileConversionEvent.eventId().toString(), fileConversionEvent);
    }

}
