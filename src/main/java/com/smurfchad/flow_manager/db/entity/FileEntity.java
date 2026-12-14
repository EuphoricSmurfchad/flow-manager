package com.smurfchad.flow_manager.db.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "file_entity")
@NoArgsConstructor
@Getter
@Setter
public class FileEntity {

    @Id
    @Column(name = "event_id", nullable = false, unique = true)
    private UUID eventId;

    @Column(name = "original_url")
    private String originalUrl;

    @Column(name = "convert_url")
    private String convertUrl;

    @Column(name = "status", nullable = false)
    private FileStatus fileStatus;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

}
