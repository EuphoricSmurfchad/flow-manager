package com.smurfchad.flow_manager.event;

import java.util.UUID;

public record FileConversionEvent(
    UUID eventId,
    String url
) {

}
