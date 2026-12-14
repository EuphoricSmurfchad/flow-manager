package com.smurfchad.flow_manager.service;

import java.io.InputStream;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.web.util.UriComponentsBuilder;

import com.smurfchad.flow_manager.db.entity.FileEntity;

import com.smurfchad.flow_manager.db.repository.FileEntityRepository;

import com.smurfchad.flow_manager.dto.FileEntityDto;
import com.smurfchad.flow_manager.exception.EmptyFileException;
import com.smurfchad.flow_manager.exception.FileNotFoundCustomException;
import com.smurfchad.flow_manager.exception.UploadToMinioException;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class FileService {

    private final FileRequestService fileRequestService;
    private final String endpoint;
    private final MinioClient minioClient;
    private final FileEntityRepository fileEntityRepository;
    private final String bucketName;

    public FileService(FileRequestService fileRequestService,
            @Value("${minio.endpoint}") String endpoint,
            MinioClient minioClient,
            FileEntityRepository fileEntityRepository,
            @Value("${minio.bucket}") String bucketName) {
        this.endpoint = endpoint;
        this.fileRequestService = fileRequestService;
        this.minioClient = minioClient;
        this.fileEntityRepository = fileEntityRepository;
        this.bucketName = bucketName;
    }

    public FileEntityDto uploadFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new EmptyFileException("Пустой файл");
        }
        UUID fileId = UUID.randomUUID();
        String objectName = fileId + "-" + file.getOriginalFilename();
        String fileUrl = uploadToMinio(file, objectName, bucketName, endpoint);
        FileEntity savedEntity = fileRequestService.saveAndSendEvent(fileId, fileUrl);
        return new FileEntityDto(
                savedEntity.getEventId(),
                savedEntity.getOriginalUrl(),
                savedEntity.getFileStatus());
    }

    private String uploadToMinio(MultipartFile file, String objectName, String bucketName, String endpoint) {
        try (InputStream inputStream = file.getInputStream()) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(inputStream, file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build());
            return UriComponentsBuilder.fromUriString(endpoint)
                    .pathSegment(bucketName, objectName)
                    .build()
                    .toUriString();
        } catch (Exception e) {
            log.error("Ошибка при загрузке файла", e);
            throw new UploadToMinioException("Ошибка при загрузке файла", e);
        }
    }

    @Transactional(readOnly = true)
    public FileEntityDto getFileEntityDto(UUID id) {
        FileEntity entity = fileEntityRepository.findById(id)
                .orElseThrow(() -> new FileNotFoundCustomException("Файл не найден"));
        return new FileEntityDto(
                entity.getEventId(),
                entity.getConvertUrl(),
                entity.getFileStatus());
    }

}
