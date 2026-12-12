package com.smurfchad.flow_manager.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.smurfchad.flow_manager.dto.ExceptionResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FileNotFoundCustomException.class)
    public ResponseEntity<ExceptionResponse> handleFileNotFoundException(FileNotFoundCustomException e){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ExceptionResponse(e.getMessage()));
    }

    @ExceptionHandler(UploadToMinioException.class)
    public ResponseEntity<ExceptionResponse> handleUploadToMinioException(UploadToMinioException e){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ExceptionResponse(e.getCause().getMessage()));
    }

    @ExceptionHandler(EmptyFileException.class)
    public ResponseEntity<ExceptionResponse> handleEmptyFileException(EmptyFileException e){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ExceptionResponse(e.getMessage()));
    }

}
