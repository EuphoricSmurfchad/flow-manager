package com.smurfchad.flow_manager.dto;

import java.time.LocalDateTime;

public record UserDto(
    String email,
    SubscriptionType subscriptionType,
    LocalDateTime endTime
) {

}
