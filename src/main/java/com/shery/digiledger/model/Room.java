package com.shery.digiledger.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.Builder.Default;

@Entity
@Table(name = "room", uniqueConstraints = @UniqueConstraint(columnNames = {"owner_id","room_number"}))
@Data @NoArgsConstructor @AllArgsConstructor
@Builder
public class Room {
	
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private Long id;

    @ManyToOne(optional=false, fetch = FetchType.LAZY) 
    @JoinColumn(name="owner_id")
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Owner owner;
    
    private String roomNumber;
    private String roomType;
    
    @Default
    private Boolean isActive = false;
}