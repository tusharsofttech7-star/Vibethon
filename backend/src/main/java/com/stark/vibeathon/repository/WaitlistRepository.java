package com.stark.vibeathon.repository;

import com.stark.vibeathon.entity.WaitlistEntry;
import com.stark.vibeathon.entity.WaitlistStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

public interface WaitlistRepository extends JpaRepository<WaitlistEntry, Long>, JpaSpecificationExecutor<WaitlistEntry> {

    @Override
    @EntityGraph(attributePaths = {"customer", "assignedTable", "assignedReservation"})
    Page<WaitlistEntry> findAll(Specification<WaitlistEntry> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "assignedTable", "assignedReservation"})
    Optional<WaitlistEntry> findWithDetailsById(Long id);

    @Query("""
            SELECT COUNT(w) FROM WaitlistEntry w
            WHERE w.requestedDate = :date
              AND w.status = :status
              AND w.createdAt <= :createdAt
            """)
    long countQueuePosition(
            @Param("date") LocalDate date,
            @Param("status") WaitlistStatus status,
            @Param("createdAt") Instant createdAt
    );

    long countByStatus(WaitlistStatus status);
}
