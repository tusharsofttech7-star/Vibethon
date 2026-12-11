package com.stark.vibeathon.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "waitlist_entries",
        indexes = {
                @Index(name = "idx_waitlist_date_status", columnList = "requested_date, status, created_at"),
                @Index(name = "idx_waitlist_customer", columnList = "customer_id, status")
        }
)
public class WaitlistEntry extends BaseEntity {

    @Column(name = "guest_name", length = 120)
    private String guestName;

    @Column(name = "guest_phone", length = 30)
    private String guestPhone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_employee_id")
    private User createdByEmployee;

    @Column(name = "requested_date", nullable = false)
    private LocalDate requestedDate;

    @Column(name = "requested_time", nullable = false)
    private LocalTime requestedTime;

    @Column(name = "party_size", nullable = false)
    private int partySize;

    @Column(name = "preferred_zone", length = 60)
    private String preferredZone;

    @Column(name = "notes", length = 300)
    private String notes;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private WaitlistStatus status = WaitlistStatus.WAITING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_table_id")
    private DiningTable assignedTable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_reservation_id")
    private Reservation assignedReservation;

    @Column(name = "seated_at")
    private Instant seatedAt;
}
