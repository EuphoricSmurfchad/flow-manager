package com.smurfchad.flow_manager.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smurfchad.flow_manager.db.entity.FileEntity;
import com.smurfchad.flow_manager.db.entity.FileStatus;
import com.smurfchad.flow_manager.db.entity.Outbox;
import com.smurfchad.flow_manager.db.entity.OutboxStatus;
import com.smurfchad.flow_manager.db.repository.FileEntityRepository;
import com.smurfchad.flow_manager.db.repository.OutboxRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileRequestService {

    private final FileEntityRepository fileEntityRepository;
    private final OutboxRepository outboxRepository;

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

    @Transactional(readOnly = true)
    public List<Outbox> findAllByStatusNew() {
        return outboxRepository.findAllByStatusNew();
    }

    @Transactional
    public void markPublished(Outbox outbox) {
        outbox.setStatus(OutboxStatus.PUBLISHED);
        outbox.setPublishedAt(LocalDateTime.now());
    }

    @Transactional
    public void markFailed(Outbox outbox) {
        outbox.incrementRetryCount();
        if (outbox.getRetryCount() >= 5) {
            outbox.setStatus(OutboxStatus.FAILED);
        }
    }

    @Transactional
    public void saveAll(List<Outbox> events){
        outboxRepository.saveAll(events);
    }

}
