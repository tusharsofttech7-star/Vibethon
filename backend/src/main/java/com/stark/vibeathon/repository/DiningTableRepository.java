package com.stark.vibeathon.repository;

import com.stark.vibeathon.entity.DiningTable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DiningTableRepository extends JpaRepository<DiningTable, Long>, JpaSpecificationExecutor<DiningTable> {

    boolean existsByTableNumberIgnoreCase(String tableNumber);

    boolean existsByTableNumberIgnoreCaseAndIdNot(String tableNumber, Long id);

    List<DiningTable> findByActiveTrueOrderByCapacityAscTableNumberAsc();

    List<DiningTable> findAllByOrderByTableNumberAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM DiningTable t WHERE t.id = :id AND t.active = true")
    Optional<DiningTable> findActiveByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM DiningTable t WHERE t.active = true AND t.capacity >= :partySize ORDER BY t.capacity ASC, t.tableNumber ASC")
    List<DiningTable> findSuitableTablesForUpdate(@Param("partySize") int partySize);

    @Query("SELECT t FROM DiningTable t WHERE t.active = true AND t.capacity >= :partySize ORDER BY t.capacity ASC, t.tableNumber ASC")
    List<DiningTable> findSuitableActiveTables(@Param("partySize") int partySize);
}
