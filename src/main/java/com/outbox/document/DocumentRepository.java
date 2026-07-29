package com.outbox.document;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByApplicationIdOrderByDocTypeAsc(Long applicationId);

    /** Bulk load for the ledger, so we do not query once per row. */
    @Query("select d from Document d join fetch d.application where d.application.id in :ids")
    List<Document> findByApplicationIdIn(@Param("ids") Collection<Long> ids);

    Optional<Document> findByApplicationIdAndDocType(Long applicationId, DocType docType);
}
