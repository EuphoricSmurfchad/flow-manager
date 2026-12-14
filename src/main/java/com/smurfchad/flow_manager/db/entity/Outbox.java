package com.smurfchad.flow_manager.db.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "outbox_flow_manager")
@NoArgsConstructor
@Getter
@Setter
public class Outbox {

    @Id
    @Column(name = "outbox_id", unique = true, nullable = false)
    private UUID outboxId;

    @Column(name = "event_id", unique = true, nullable = false)
    private UUID eventId;

    @Column(name = "url", nullable = false)
    private String url;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    private int retryCount = 0;
    private OutboxStatus status = OutboxStatus.NEW;
    private static final int MAX_RETRIES = 3;
    
    public void markPublished(LocalDateTime now) {
        this.status = OutboxStatus.PUBLISHED;
        this.publishedAt = now;
    }

    public void markFailed() {
        this.retryCount++;
        if (this.retryCount >= MAX_RETRIES) {
            this.status = OutboxStatus.FAILED;
        }
    }

}
