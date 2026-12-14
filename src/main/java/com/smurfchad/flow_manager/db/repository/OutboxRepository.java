package com.smurfchad.flow_manager.db.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import com.smurfchad.flow_manager.db.entity.Outbox;
import com.smurfchad.flow_manager.db.entity.OutboxStatus;

@Repository
public interface OutboxRepository extends JpaRepository<Outbox, UUID> {

    List<Outbox> findAllByStatus(OutboxStatus status);
}
