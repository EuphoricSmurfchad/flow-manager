package com.smurfchad.flow_manager.contoller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.smurfchad.flow_manager.dto.FileEntityDto;
import com.smurfchad.flow_manager.dto.SubscriptionDto;
import com.smurfchad.flow_manager.dto.UserDto;

import com.smurfchad.flow_manager.service.FileService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;

import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
@Slf4j
public class FileController {

    private final FileService fileService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileEntityDto> uploadFile(@RequestPart("file") MultipartFile file,
            @RequestHeader("X-User-Login") String login) {
        FileEntityDto fileEntityDto = fileService.uploadFile(file, login);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(fileEntityDto.eventId())
                .toUri();
        return ResponseEntity.created(location).body(fileEntityDto);
    }

    @PostMapping("/users")
    public ResponseEntity<UserDto> createUser(@RequestHeader("X-User-Login") String login,
            @RequestBody SubscriptionDto subscriptionDto) {
        UserDto userDto = fileService.createUser(login, subscriptionDto);
        log.info("Создан новый пользователь {} с подпиской {}, {}",
                login, subscriptionDto.subscriptionType(), subscriptionDto.endTime());
        return ResponseEntity.status(201).body(userDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FileEntityDto> getMethodName(@PathVariable UUID id) {
        return ResponseEntity.ok(fileService.getFileEntityDto(id));
    }

}
