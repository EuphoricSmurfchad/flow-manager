package com.smurfchad.flow_manager.event;

import java.util.UUID;

public record FileConversionFailEvent(
    UUID outboxId,
    UUID eventId
) {

}
