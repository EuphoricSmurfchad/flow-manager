package com.smurfchad.flow_manager.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.smurfchad.flow_manager.dto.ExceptionResponse;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(FileNotFoundCustomException.class)
    public ResponseEntity<ExceptionResponse> handleFileNotFoundException(FileNotFoundCustomException e){
        log.error("Пойман FileNotFoundCustomException, ", e.getCause());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ExceptionResponse(e.getMessage()));
    }
    
    @ExceptionHandler(UploadToMinioException.class)
    public ResponseEntity<ExceptionResponse> handleUploadToMinioException(UploadToMinioException e){
        log.error("Пойман UploadToMinioException, ", e.getCause());
        return ResponseEntity.status(500).build();
    }
    
    @ExceptionHandler(EmptyFileException.class)
    public ResponseEntity<ExceptionResponse> handleEmptyFileException(EmptyFileException e){
        log.error("Пойман EmptyFileException, ", e.getCause());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ExceptionResponse(e.getCause().getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionResponse> handleUnknownCheckedException(Exception e){
        log.error("Пойман неизвестный проверяемый exception, ", e.getMessage());
        return ResponseEntity.status(500).body(new ExceptionResponse(e.getMessage()));
    }

    @ExceptionHandler(OutboxNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleOutboxNotFoundException(OutboxNotFoundException e){
        log.error("Пойман OutboxNotFoundException, ", e.getCause());
        return ResponseEntity.status(404).body(new ExceptionResponse(e.getMessage()));
    }

    @ExceptionHandler(SubscriptionAccessException.class)
    public ResponseEntity<ExceptionResponse> handleSubscriptionAccessException(SubscriptionAccessException e){
        log.error("Пойман SubscriptionAccessException, ", e.getCause());
        return ResponseEntity.status(400).body(new ExceptionResponse(e.getMessage()));
    } 

}
