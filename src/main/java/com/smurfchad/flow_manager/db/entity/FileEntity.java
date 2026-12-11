package com.smurfchad.flow_manager.db.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "file_to_convert")
@NoArgsConstructor
@Getter
@Setter
public class FileEntity {

    @Id
    @Column(name = "event_id", nullable = false, unique = true)
    private UUID eventId;

    @Column(name = "url", nullable = false)
    private String url;

    @Column(name = "status")
    private FileStatus fileStatus;

}
