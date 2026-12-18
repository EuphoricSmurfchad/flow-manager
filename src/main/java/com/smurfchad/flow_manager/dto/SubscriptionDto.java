package com.smurfchad.flow_manager.dto;

import java.time.LocalDateTime;

public record SubscriptionDto(
        SubscriptionType subscriptionType,
        LocalDateTime endTime) {

}
