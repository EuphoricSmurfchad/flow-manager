package com.smurfchad.flow_manager.exception;

public class OutboxNotFoundException extends RuntimeException {

    public OutboxNotFoundException(String message) {
        super(message);
    }

}
