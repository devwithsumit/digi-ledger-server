package com.shery.digiledger.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "monthly_record", uniqueConstraints = @UniqueConstraint(columnNames = { "room_id", "year", "month" }))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "room_id")
    private Room room;

    private Integer year;
    private Integer month;
    private Integer currentUnit; // entered
    private BigDecimal electricityRate; // snapshot

    private BigDecimal rentSnapshot; // snapshot
    private String rentStatus = "UNPAID";
    private String electricityStatus = "UNPAID";
    private String notes;

    // ⭐ New fields ⭐
    private Integer previousUnit; // snapshot from previous month
    private BigDecimal electricityBill; // (current - previous) * rate
    private LocalDate paymentDate; // set when rent marked PAID

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}