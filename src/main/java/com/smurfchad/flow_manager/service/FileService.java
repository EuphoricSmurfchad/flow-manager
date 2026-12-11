package com.smurfchad.flow_manager.service;

import java.io.InputStream;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import com.smurfchad.flow_manager.config.KafkaConfig;
import com.smurfchad.flow_manager.db.entity.FileEntity;
import com.smurfchad.flow_manager.db.entity.FileStatus;
import com.smurfchad.flow_manager.db.repository.FileEntityRepository;
import com.smurfchad.flow_manager.dto.FileEntityDto;
import com.smurfchad.flow_manager.event.FileConversionEvent;

import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class FileService {

    private final FileEntityRepository fileEntityRepository;
    private final MinioClient minioClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String endpoint;
    private final FileService fileService;
    private final String topic;

    public FileService(FileEntityRepository fileEntityRepository,
            MinioClient minioClient,
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${minio.endpoint}") String endpoint,
            @Lazy FileService fileService,
            @Value(KafkaConfig.FILE_CONVERSION_REQUEST_TOPIC) String topic) {
        this.fileEntityRepository = fileEntityRepository;
        this.minioClient = minioClient;
        this.kafkaTemplate = kafkaTemplate;
        this.endpoint = endpoint;
        this.fileService = fileService;
        this.topic = topic;
    }

    public UUID uploadFile(MultipartFile file) {
        UUID fileId = UUID.randomUUID();
        String originalName = file.getOriginalFilename();
        String objectName = (originalName != null && !originalName.isBlank())
                ? originalName
                : "file-" + fileId;
        String bucketName = fileId.toString();
        try {
            minioClient.makeBucket(
                    MakeBucketArgs.builder()
                            .bucket(bucketName)
                            .build());
        } catch (Exception e) {
            log.error("Ошибка при создании бэкета", e);
            throw new RuntimeException(e);
        }
        String fileUrl = uploadToMinio(file, objectName, bucketName, endpoint);
        fileService.saveAndSendEvent(fileId, fileUrl);

        return fileId;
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
            throw new RuntimeException(e);
        }
    }

    @Transactional
    public void saveAndSendEvent(UUID fileId, String fileUrl) {
        FileEntity entity = new FileEntity();
        entity.setEventId(fileId);
        entity.setUrl(fileUrl);
        entity.setFileStatus(FileStatus.PROCESSING);
        fileEntityRepository.save(entity);
        FileConversionEvent event = new FileConversionEvent(fileId, fileUrl);
        kafkaTemplate.send(topic, fileId.toString(), event);
    }

    @Transactional(readOnly = true)
    public FileEntityDto getFileEntityDto(UUID id) {
        FileEntity entity = fileEntityRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return new FileEntityDto(
                entity.getEventId(),
                entity.getUrl(),
                entity.getFileStatus());
    }

}
