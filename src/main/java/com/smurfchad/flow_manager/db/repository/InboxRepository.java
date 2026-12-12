package com.smurfchad.flow_manager.db.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smurfchad.flow_manager.db.entity.Inbox;

@Repository
public interface InboxRepository extends JpaRepository<Inbox, Long> {

    boolean existsByEventId(UUID eventId);
}
