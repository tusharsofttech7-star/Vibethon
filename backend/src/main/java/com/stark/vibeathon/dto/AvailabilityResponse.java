package com.stark.vibeathon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityResponse {

    private LocalDate date;
    private LocalTime time;
    private LocalTime endTime;
    private int partySize;
    private DiningTableResponse recommendedTable;
    private List<DiningTableResponse> tables;
    private int availableCount;
    private List<LocalTime> alternativeSlots;
}
