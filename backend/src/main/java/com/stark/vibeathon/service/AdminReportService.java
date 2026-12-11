package com.stark.vibeathon.service;

import com.stark.vibeathon.dto.AdminReportResponse;

import java.time.LocalDate;

public interface AdminReportService {

    AdminReportResponse getReportSummary(LocalDate startDate, LocalDate endDate);
}
