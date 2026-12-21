package com.portfolio.engine.repository;

import com.portfolio.engine.model.AuditEntry;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;

import java.util.List;

/**
 * Deliberately extends the bare {@link Repository} instead of {@code JpaRepository}, so only the
 * methods declared here exist. There is no delete and no update: the audit log can only grow.
 */
public interface AuditEntryRepository extends Repository<AuditEntry, Long> {

    AuditEntry save(AuditEntry entry);

    /** Newest first. Loads each entry's violations in the same query. */
    @EntityGraph(attributePaths = "violations")
    List<AuditEntry> findByClientIdOrderByCreatedAtDescIdDesc(Long clientId);
}
