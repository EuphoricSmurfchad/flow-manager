package com.smurfchad.flow_manager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import com.smurfchad.flow_manager.db.entity.FileEntity;
import com.smurfchad.flow_manager.db.entity.FileStatus;
import com.smurfchad.flow_manager.db.repository.FileEntityRepository;
import com.smurfchad.flow_manager.dto.FileEntityDto;
import com.smurfchad.flow_manager.dto.SubscriptionDto;
import com.smurfchad.flow_manager.dto.SubscriptionType;
import com.smurfchad.flow_manager.dto.UserDto;
import com.smurfchad.flow_manager.exception.EmptyFileException;
import com.smurfchad.flow_manager.exception.FileNotFoundCustomException;
import com.smurfchad.flow_manager.exception.SubscriptionAccessException;
import com.smurfchad.flow_manager.feign.SubscriptionClient;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;

@ExtendWith(MockitoExtension.class)
class FileServiceTest {

    private static final long ONE_HUNDRED_MB = 100L * 1024 * 1024;
    private static final String ENDPOINT = "http://localhost:9000";
    private static final String BUCKET = "test-bucket";
    private static final String LOGIN = "user@example.com";

    @Mock
    private FileRequestService fileRequestService;

    @Mock
    private MinioClient minioClient;

    @Mock
    private FileEntityRepository fileEntityRepository;

    @Mock
    private SubscriptionClient subscriptionClient;

    private FileService fileService;

    @BeforeEach
    void setUp() {
        fileService = new FileService(
                fileRequestService,
                ENDPOINT,
                minioClient,
                fileEntityRepository,
                BUCKET,
                subscriptionClient);
    }

    @Test
    @DisplayName("пустой файл -> EmptyFileException")
    void uploadFile_emptyFile_throwsEmptyFileException() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(true);

        assertThrows(EmptyFileException.class, () -> fileService.uploadFile(file, LOGIN));

        verify(subscriptionClient, never()).getUser(any());
        verify(fileRequestService, never()).saveAndSendEvent(any(), any());
    }

    @Test
    @DisplayName("FREE подписка, файл >= 100MB -> SubscriptionAccessException")
    void uploadFile_freeSubscription_largeFile_throwsSubscriptionAccessException() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(ONE_HUNDRED_MB);

        UserDto userDto = new UserDto(LOGIN, SubscriptionType.FREE, LocalDateTime.now().plusDays(10));
        when(subscriptionClient.getUser(LOGIN)).thenReturn(userDto);

        assertThrows(SubscriptionAccessException.class, () -> fileService.uploadFile(file, LOGIN));

        verify(fileRequestService, never()).saveAndSendEvent(any(), any());
    }

    @Test
    @DisplayName("FREE подписка, файл < 100MB -> успешная загрузка")
    void uploadFile_freeSubscription_smallFile_success() throws Exception {
        MultipartFile file = mockMultipartFile("test.txt", "text/plain", ONE_HUNDRED_MB - 1);

        UserDto userDto = new UserDto(LOGIN, SubscriptionType.FREE, LocalDateTime.now().plusDays(10));
        when(subscriptionClient.getUser(LOGIN)).thenReturn(userDto);

        FileEntity savedEntity = new FileEntity();
        UUID eventId = UUID.randomUUID();
        savedEntity.setEventId(eventId);
        savedEntity.setOriginalUrl("http://localhost:9000/test-bucket/some-file");
        savedEntity.setFileStatus(FileStatus.PROCESSING);
        when(fileRequestService.saveAndSendEvent(any(UUID.class), any(String.class))).thenReturn(savedEntity);

        FileEntityDto result = fileService.uploadFile(file, LOGIN);

        assertEquals(eventId, result.eventId());
        assertEquals("http://localhost:9000/test-bucket/some-file", result.url());
        assertEquals(FileStatus.PROCESSING, result.status());
        verify(minioClient).putObject(any(PutObjectArgs.class));
        verify(fileRequestService).saveAndSendEvent(any(UUID.class), any(String.class));
    }

    @Test
    @DisplayName("PAID подписка истекла, файл >= 100MB -> SubscriptionAccessException")
    void uploadFile_paidExpired_largeFile_throwsSubscriptionAccessException() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(ONE_HUNDRED_MB);

        UserDto userDto = new UserDto(LOGIN, SubscriptionType.PAID, LocalDateTime.now().minusDays(1));
        when(subscriptionClient.getUser(LOGIN)).thenReturn(userDto);

        assertThrows(SubscriptionAccessException.class, () -> fileService.uploadFile(file, LOGIN));

        verify(fileRequestService, never()).saveAndSendEvent(any(), any());
    }

    @Test
    @DisplayName("PAID подписка истекла, файл < 100MB -> успешная загрузка")
    void uploadFile_paidExpired_smallFile_success() throws Exception {
        MultipartFile file = mockMultipartFile("test.txt", "text/plain", ONE_HUNDRED_MB - 1);

        UserDto userDto = new UserDto(LOGIN, SubscriptionType.PAID, LocalDateTime.now().minusDays(1));
        when(subscriptionClient.getUser(LOGIN)).thenReturn(userDto);

        FileEntity savedEntity = new FileEntity();
        UUID eventId = UUID.randomUUID();
        savedEntity.setEventId(eventId);
        savedEntity.setOriginalUrl("http://localhost:9000/test-bucket/some-file");
        savedEntity.setFileStatus(FileStatus.PROCESSING);
        when(fileRequestService.saveAndSendEvent(any(UUID.class), any(String.class))).thenReturn(savedEntity);

        FileEntityDto result = fileService.uploadFile(file, LOGIN);

        assertEquals(eventId, result.eventId());
        verify(minioClient).putObject(any(PutObjectArgs.class));
        verify(fileRequestService).saveAndSendEvent(any(UUID.class), any(String.class));
    }

    @Test
    @DisplayName("PAID подписка активна, файл >= 100MB -> успешная загрузка")
    void uploadFile_paidActive_largeFile_success() throws Exception {
        MultipartFile file = mockMultipartFile("big.bin", "application/octet-stream", ONE_HUNDRED_MB);

        UserDto userDto = new UserDto(LOGIN, SubscriptionType.PAID, LocalDateTime.now().plusDays(10));
        when(subscriptionClient.getUser(LOGIN)).thenReturn(userDto);

        FileEntity savedEntity = new FileEntity();
        UUID eventId = UUID.randomUUID();
        savedEntity.setEventId(eventId);
        savedEntity.setOriginalUrl("http://localhost:9000/test-bucket/big-file");
        savedEntity.setFileStatus(FileStatus.PROCESSING);
        when(fileRequestService.saveAndSendEvent(any(UUID.class), any(String.class))).thenReturn(savedEntity);

        FileEntityDto result = fileService.uploadFile(file, LOGIN);

        assertEquals(eventId, result.eventId());
        verify(minioClient).putObject(any(PutObjectArgs.class));
        verify(fileRequestService).saveAndSendEvent(any(UUID.class), any(String.class));
    }

    @Test
    @DisplayName("PAID подписка активна, файл < 100MB -> успешная загрузка")
    void uploadFile_paidActive_smallFile_success() throws Exception {
        MultipartFile file = mockMultipartFile("small.txt", "text/plain", 1024);

        UserDto userDto = new UserDto(LOGIN, SubscriptionType.PAID, LocalDateTime.now().plusDays(10));
        when(subscriptionClient.getUser(LOGIN)).thenReturn(userDto);

        FileEntity savedEntity = new FileEntity();
        UUID eventId = UUID.randomUUID();
        savedEntity.setEventId(eventId);
        savedEntity.setOriginalUrl("http://localhost:9000/test-bucket/small-file");
        savedEntity.setFileStatus(FileStatus.PROCESSING);
        when(fileRequestService.saveAndSendEvent(any(UUID.class), any(String.class))).thenReturn(savedEntity);

        FileEntityDto result = fileService.uploadFile(file, LOGIN);

        assertEquals(eventId, result.eventId());
        verify(minioClient).putObject(any(PutObjectArgs.class));
    }

    

    private MultipartFile mockMultipartFile(String originalFilename, String contentType, long size) throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(size);
        when(file.getOriginalFilename()).thenReturn(originalFilename);
        when(file.getContentType()).thenReturn(contentType);
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[] {1, 2, 3}));
        return file;
    }
}
