package com.smurfchad.flow_manager.contoller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.smurfchad.flow_manager.dto.FileEntityDto;
import com.smurfchad.flow_manager.service.FileService;

import lombok.RequiredArgsConstructor;

import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;



@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadFile(@RequestPart("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Bad request");
        }
        UUID eventId = fileService.uploadFile(file);
        return ResponseEntity.ok(eventId.toString());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FileEntityDto> getMethodName(@PathVariable UUID id) {
        return ResponseEntity.ok(fileService.getFileEntityDto(id));
    }
    

}
