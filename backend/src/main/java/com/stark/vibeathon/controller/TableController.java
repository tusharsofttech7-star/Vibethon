package com.stark.vibeathon.controller;

import com.stark.vibeathon.dto.ApiResponse;
import com.stark.vibeathon.dto.AvailabilityResponse;
import com.stark.vibeathon.dto.DiningTableResponse;
import com.stark.vibeathon.entity.TableStatus;
import com.stark.vibeathon.service.TableService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
public class TableController {

    private final TableService tableService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<DiningTableResponse>>> listActiveTables(
            @RequestParam(required = false) String zone,
            @RequestParam(required = false) TableStatus status,
            @RequestParam(required = false) Integer minCapacity
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                tableService.getActiveTables(zone, status, minCapacity),
                "Active dining tables retrieved"
        ));
    }

    @GetMapping("/availability")
    public ResponseEntity<ApiResponse<AvailabilityResponse>> checkAvailability(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time,
            @RequestParam int partySize
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                tableService.getAvailability(date, time, partySize),
                "Table availability checked"
        ));
    }
}
