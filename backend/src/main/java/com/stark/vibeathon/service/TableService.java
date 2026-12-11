package com.stark.vibeathon.service;

import com.stark.vibeathon.dto.AvailabilityResponse;
import com.stark.vibeathon.dto.DiningTableRequest;
import com.stark.vibeathon.dto.DiningTableResponse;
import com.stark.vibeathon.entity.TableStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface TableService {

    List<DiningTableResponse> getActiveTables(String zone, TableStatus status, Integer minCapacity);

    AvailabilityResponse getAvailability(LocalDate date, LocalTime time, int partySize);

    AvailabilityResponse suggestWalkInAvailability(int partySize);

    List<DiningTableResponse> getAllTablesAdmin();

    DiningTableResponse createTable(DiningTableRequest request);

    DiningTableResponse updateTable(Long tableId, DiningTableRequest request);

    void deleteOrRetireTable(Long tableId);

    DiningTableResponse updateTableStatus(Long tableId, TableStatus status);
}
