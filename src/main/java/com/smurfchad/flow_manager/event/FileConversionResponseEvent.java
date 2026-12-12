package com.smurfchad.flow_manager.event;

import java.util.UUID;

public record FileConversionResponseEvent(
    UUID eventId,
    String url,
    boolean isDone
) {

}
