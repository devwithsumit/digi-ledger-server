package com.shery.digiledger.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "occupancy_record")
@Data @NoArgsConstructor @AllArgsConstructor
public class OccupancyRecord {
	
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private Long id;
    
    @ManyToOne(optional=false) @JoinColumn(name="room_id")
    private Room room;
    
    private String tenantName;
    
    private String phone;
    private Integer peopleCount;
    private BigDecimal rentAmount;
    
    private LocalDate startDate;
    private LocalDate endDate;   // nullable => active
    
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}