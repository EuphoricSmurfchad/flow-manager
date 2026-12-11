package com.smurfchad.flow_manager.db.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smurfchad.flow_manager.db.entity.FileEntity;

@Repository
public interface FileEntityRepository extends JpaRepository<FileEntity, UUID> {

}
