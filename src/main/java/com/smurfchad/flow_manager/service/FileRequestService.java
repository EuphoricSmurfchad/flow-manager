package com.smurfchad.flow_manager.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smurfchad.flow_manager.config.KafkaConfig;
import com.smurfchad.flow_manager.db.entity.FileEntity;
import com.smurfchad.flow_manager.db.entity.FileStatus;
import com.smurfchad.flow_manager.db.entity.Outbox;
import com.smurfchad.flow_manager.db.repository.FileEntityRepository;
import com.smurfchad.flow_manager.db.repository.OutboxRepository;
import com.smurfchad.flow_manager.event.FileConversionEvent;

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
            @Value(KafkaConfig.FILE_CONVERSION_REQUEST_TOPIC) String topic,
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

    @Scheduled(fixedDelay = 10000)
    @Transactional
    public void processOutboxEvents(){
        List<Outbox> events = outboxRepository.findAllUnpublishedEvents();
        if (events.isEmpty()){
            return;
        }
        List<Outbox> processedEvents = events.stream()
                .peek(event -> send(event))
                .peek(event -> event.setPublishedAt(LocalDateTime.now()))
                .toList();
        outboxRepository.saveAll(processedEvents);
    }

    private void send(Outbox outbox){
        FileConversionEvent fileConversionEvent = new FileConversionEvent(
            outbox.getEventId(),
            outbox.getUrl()
        );
        kafkaTemplate.send(topic, fileConversionEvent.eventId().toString(), fileConversionEvent);
    }

}
