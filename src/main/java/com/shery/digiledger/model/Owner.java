package com.shery.digiledger.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "owner")
@Data @NoArgsConstructor @AllArgsConstructor
@Builder
public class Owner {
	
	// 1. Primary Key linked to User ID
    @Id
    private Long id;
    
 // 2. One-to-One mapping back to User
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "id")
    private User user;
    
    
 // 3. Profile-specific fields (copied from the old schema)
    private String phone;
    
    @Default
    private BigDecimal electricityRate = new BigDecimal(10);
    
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
    
    
    // 4. One-to-Many relationship to Rooms (The Room entity will use the 'owner' field)
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true,
    		fetch = FetchType.LAZY)
    @ToString.Exclude // <--- ADD THIS
    @EqualsAndHashCode.Exclude // <--- ADD THIS
    private List<Room> rooms;
}
