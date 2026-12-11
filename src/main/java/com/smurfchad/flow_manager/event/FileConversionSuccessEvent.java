package com.smurfchad.flow_manager.event;

import java.util.UUID;

public record FileConversionSuccessEvent(
    UUID outboxId,
    UUID eventId,
    String url
) {
    
}
