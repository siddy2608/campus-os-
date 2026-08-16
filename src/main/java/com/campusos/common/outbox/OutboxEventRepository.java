package com.campusos.common.outbox;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    /**
     * Returns up to {@code limit} unpublished events ordered oldest-first.
     * A cap on {@code attempts} avoids poison-pill rows consuming all relay cycles.
     */
    @Query("""
            select e from OutboxEvent e
            where e.publishedAt is null
              and e.attempts < :maxAttempts
            order by e.createdAt asc
            limit :limit
            """)
    List<OutboxEvent> findUnpublished(@Param("limit") int limit, @Param("maxAttempts") int maxAttempts);
}
