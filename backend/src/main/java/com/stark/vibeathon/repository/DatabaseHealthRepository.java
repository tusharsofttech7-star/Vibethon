package com.stark.vibeathon.repository;

import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * Verifies live PostgreSQL connectivity and JPA EntityManagerFactory health
 * using read-only metadata queries without altering existing tables or data.
 */
@Repository
@RequiredArgsConstructor
public class DatabaseHealthRepository {

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;
    private final EntityManagerFactory entityManagerFactory;

    @Transactional(readOnly = true)
    public DatabaseMetadataSnapshot checkDatabaseConnectivity() {
        long startNanos = System.nanoTime();

        DbIdentity identity = jdbcTemplate.queryForObject(
                "SELECT current_database() AS db_name, current_schema() AS schema_name",
                (rs, rowNum) -> new DbIdentity(rs.getString("db_name"), rs.getString("schema_name"))
        );

        String productName = "PostgreSQL";
        String productVersion = "unknown";
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            productName = metaData.getDatabaseProductName();
            productVersion = metaData.getDatabaseProductVersion();
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to read PostgreSQL connection metadata", ex);
        }

        long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L;

        return new DatabaseMetadataSnapshot(
                identity != null ? identity.databaseName() : "unknown",
                identity != null ? identity.schemaName() : "unknown",
                productName,
                productVersion,
                entityManagerFactory.isOpen(),
                elapsedMs
        );
    }

    private record DbIdentity(String databaseName, String schemaName) {
    }

    public record DatabaseMetadataSnapshot(
            String database,
            String schema,
            String productName,
            String productVersion,
            boolean jpaActive,
            long responseTimeMs
    ) {
    }
}
