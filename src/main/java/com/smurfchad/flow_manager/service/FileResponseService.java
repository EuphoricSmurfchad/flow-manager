package com.smurfchad.flow_manager.service;

import java.util.UUID;

import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.smurfchad.flow_manager.db.entity.FileEntity;
import com.smurfchad.flow_manager.db.entity.FileStatus;
import com.smurfchad.flow_manager.db.repository.FileEntityRepository;
import com.smurfchad.flow_manager.dto.FileEntityDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FileResponseService {

    private final FileEntityRepository repository;

    @Transactional
    public FileEntityDto updateFileEntityFailEvent(UUID id) {
        FileEntity fileEntity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404)));
        fileEntity.setFileStatus(FileStatus.FAIL);
        fileEntity.setUrl(null);
        repository.save(fileEntity);
        return new FileEntityDto(
                fileEntity.getEventId(),
                null,
                fileEntity.getFileStatus());
    }

    public FileEntityDto updateFileEntitySuccessEvent(UUID id, String url) {
        FileEntity fileEntity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404)));
        fileEntity.setFileStatus(FileStatus.SUCCESS);
        fileEntity.setUrl(url);
        repository.save(fileEntity);
        return new FileEntityDto(
                fileEntity.getEventId(),
                fileEntity.getUrl(),
                fileEntity.getFileStatus());
    }

}
