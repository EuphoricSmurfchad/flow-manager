package com.smurfchad.flow_manager.service;

import java.io.FileNotFoundException;
import java.util.UUID;



import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import com.smurfchad.flow_manager.db.entity.FileEntity;
import com.smurfchad.flow_manager.db.entity.FileStatus;
import com.smurfchad.flow_manager.db.entity.Inbox;
import com.smurfchad.flow_manager.db.repository.FileEntityRepository;
import com.smurfchad.flow_manager.db.repository.InboxRepository;
import com.smurfchad.flow_manager.exception.FileNotFoundCustomException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileResponseService {

        private final FileEntityRepository fileEntityRepository;
        private final InboxRepository inboxRepository;

        @Transactional
        public void updateFileEntitySuccessEvent(UUID id, String url, boolean isDone) {
                if (inboxRepository.existsByEventId(id)) {
                        log.info("Найден ивент в таблице inbox с id {}", id);
                        return;
                }
                FileEntity fileEntity = fileEntityRepository.findById(id)
                                .orElseThrow(() -> new FileNotFoundCustomException("Файл не найден"));
                if (!fileEntity.getFileStatus().equals(FileStatus.PROCESSING)) {
                        log.info("Событие уже было обработано");
                        return;
                }
                fileEntity.setFileStatus(isDone ? FileStatus.SUCCESS : FileStatus.FAIL);
                fileEntity.setConvertUrl(isDone ? url : null);
                fileEntityRepository.save(fileEntity);
                Inbox inbox = new Inbox();
                inbox.setEventId(id);
                inboxRepository.save(inbox);
                log.info("Ивент {} сохранен в inbox", id);
        }

}
