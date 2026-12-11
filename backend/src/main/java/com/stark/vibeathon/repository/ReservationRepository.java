package com.stark.vibeathon.repository;

import com.stark.vibeathon.entity.Reservation;
import com.stark.vibeathon.entity.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long>, JpaSpecificationExecutor<Reservation> {

    @Override
    @EntityGraph(attributePaths = {"customer", "table"})
    Page<Reservation> findAll(Specification<Reservation> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "table"})
    Optional<Reservation> findWithDetailsById(Long id);

    @Query("""
            SELECT COUNT(r) > 0 FROM Reservation r
            WHERE r.table.id = :tableId
              AND r.status IN :activeStatuses
              AND r.startDateTime < :endDateTime
              AND r.endDateTime > :startDateTime
            """)
    boolean existsOverlappingReservation(
            @Param("tableId") Long tableId,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime,
            @Param("activeStatuses") Collection<ReservationStatus> activeStatuses
    );

    @Query("""
            SELECT COUNT(r) > 0 FROM Reservation r
            WHERE r.table.id = :tableId
              AND r.id <> :excludeId
              AND r.status IN :activeStatuses
              AND r.startDateTime < :endDateTime
              AND r.endDateTime > :startDateTime
            """)
    boolean existsOverlappingReservationExcludingId(
            @Param("tableId") Long tableId,
            @Param("excludeId") Long excludeId,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime,
            @Param("activeStatuses") Collection<ReservationStatus> activeStatuses
    );

    @EntityGraph(attributePaths = {"table"})
    @Query("""
            SELECT r FROM Reservation r
            WHERE r.status IN :activeStatuses
              AND r.startDateTime < :endDateTime
              AND r.endDateTime > :startDateTime
            """)
    List<Reservation> findOverlappingActiveReservations(
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime,
            @Param("activeStatuses") Collection<ReservationStatus> activeStatuses
    );

    @EntityGraph(attributePaths = {"table"})
    @Query("""
            SELECT r FROM Reservation r
            WHERE r.reservationDate = :date
              AND r.status IN :activeStatuses
            """)
    List<Reservation> findActiveByDate(
            @Param("date") LocalDate date,
            @Param("activeStatuses") Collection<ReservationStatus> activeStatuses
    );

    @EntityGraph(attributePaths = {"customer", "table"})
    List<Reservation> findByReservationDateBetweenOrderByReservationDateAscStartTimeAsc(
            LocalDate startDate,
            LocalDate endDate
    );

    boolean existsByTableIdAndStatus(Long tableId, ReservationStatus status);

    boolean existsByTableId(Long tableId);

    boolean existsByConfirmationCode(String confirmationCode);
}
