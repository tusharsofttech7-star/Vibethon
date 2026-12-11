package com.stark.vibeathon.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "dining_tables",
        indexes = {
                @Index(name = "idx_dining_tables_number", columnList = "table_number", unique = true),
                @Index(name = "idx_dining_tables_status_cap", columnList = "active, status, capacity")
        }
)
public class DiningTable extends BaseEntity {

    @Column(name = "table_number", nullable = false, unique = true, length = 20)
    private String tableNumber;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @Column(name = "zone", nullable = false, length = 60)
    private String zone;

    @Column(name = "pos_x", nullable = false)
    private int posX;

    @Column(name = "pos_y", nullable = false)
    private int posY;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "shape", nullable = false, length = 20)
    private TableShape shape = TableShape.SQUARE;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TableStatus status = TableStatus.AVAILABLE;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Version
    private Long version;
}
