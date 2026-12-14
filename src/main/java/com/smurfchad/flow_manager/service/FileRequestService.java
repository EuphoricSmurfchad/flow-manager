package com.smurfchad.flow_manager.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smurfchad.flow_manager.db.entity.FileEntity;
import com.smurfchad.flow_manager.db.entity.FileStatus;
import com.smurfchad.flow_manager.db.entity.Outbox;
import com.smurfchad.flow_manager.db.entity.OutboxStatus;
import com.smurfchad.flow_manager.db.repository.FileEntityRepository;
import com.smurfchad.flow_manager.db.repository.OutboxRepository;
import com.smurfchad.flow_manager.event.FileConversionEvent;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class FileRequestService {

    private final FileEntityRepository fileEntityRepository;
    private final KafkaTemplate<Object, Object> kafkaTemplate;
    private final String topic;
    private final OutboxRepository outboxRepository;

    public FileRequestService(FileEntityRepository fileEntityRepository,
            KafkaTemplate<Object, Object> kafkaTemplate,
            @Value("${app.kafka.topics.file-conversion-request}") String topic,
            OutboxRepository outboxRepository) {
        this.fileEntityRepository = fileEntityRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
        this.outboxRepository = outboxRepository;
    }

    @Transactional
    public FileEntity saveAndSendEvent(UUID fileId, String fileUrl) {
        FileEntity entity = new FileEntity();
        entity.setEventId(fileId);
        entity.setOriginalUrl(fileUrl);
        entity.setFileStatus(FileStatus.PROCESSING);
        fileEntityRepository.save(entity);
        Outbox outbox = new Outbox();
        outbox.setOutboxId(UUID.randomUUID());
        outbox.setEventId(fileId);
        outbox.setUrl(fileUrl);
        outboxRepository.save(outbox);
        log.info("Файл {} сохранен в outbox", fileId);
        return entity;
    }


    private CompletableFuture<SendResult<Object, Object>> send(Outbox outbox) {
        FileConversionEvent fileConversionEvent = new FileConversionEvent(
                outbox.getEventId(),
                outbox.getUrl());
        return kafkaTemplate.send(topic, fileConversionEvent.eventId().toString(), fileConversionEvent);
    }

    @Transactional(readOnly = true)
    public List<Outbox> findAllByStatusNew(){
        return outboxRepository.findAllByStatus(OutboxStatus.NEW);
    }

    @Transactional
    public void sendAllUnpublishedEvents(List<Outbox> events){
        for (Outbox event : events) {
            try {
                this.send(event).get(5, TimeUnit.SECONDS);
                event.markPublished(LocalDateTime.now());
                log.info("Событие с id {} отправлено", event.getEventId());
            } catch (Exception e) {
                log.error("Ошибка отправки в outbox, id = {}, попытка", 
                    event.getEventId(),
                    event.getRetryCount() + 1,
                    e
                );
                event.markFailed();
            }
        }
        outboxRepository.saveAll(events);
    }



}
