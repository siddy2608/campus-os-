package com.campusos.admin.mysql.repository;

import com.campusos.admin.mysql.entity.AuditLog;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    @Query("""
            select a from AuditLog a
            where (:actor is null or lower(a.actor) like lower(concat('%', :actor, '%')))
              and (:aggregateType is null or a.aggregateType = :aggregateType)
              and (:from is null or a.occurredAt >= :from)
              and (:to is null or a.occurredAt <= :to)
            order by a.occurredAt desc
            """)
    List<AuditLog> search(@Param("actor") String actor,
                          @Param("aggregateType") String aggregateType,
                          @Param("from") Instant from,
                          @Param("to") Instant to);
}
