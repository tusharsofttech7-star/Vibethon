package com.stark.vibeathon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DatabaseHealthResponse {

    private String status;
    private String database;
    private String schema;
    private String databaseProduct;
    private String databaseVersion;
    private boolean jpaActive;
    private long responseTimeMs;
}
