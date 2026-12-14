package com.smurfchad.flow_manager.db.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.smurfchad.flow_manager.db.entity.Outbox;

@Repository
public interface OutboxRepository extends JpaRepository<Outbox, UUID> {

    @Query(value = """
            SELECT * FROM outbox_flow_manager
            WHERE CAST(status AS text) = :#{T(com.smurfchad.flow_manager.db.entity.OutboxStatus).NEW.name()}
            ORDER BY created_at ASC
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<Outbox> findAllByStatusNew();
}
