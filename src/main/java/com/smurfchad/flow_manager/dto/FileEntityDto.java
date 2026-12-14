package com.smurfchad.flow_manager.dto;

import java.util.UUID;

import com.smurfchad.flow_manager.db.entity.FileStatus;

public record FileEntityDto(
    UUID eventId,
    String url,
    FileStatus status
) {

}
