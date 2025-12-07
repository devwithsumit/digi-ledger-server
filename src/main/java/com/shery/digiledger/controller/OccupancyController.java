package com.shery.digiledger.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shery.digiledger.dto.occupancy.OccupancyCreationDto;
import com.shery.digiledger.dto.occupancy.OccupancyResponseDto;
import com.shery.digiledger.service.OccupancyService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/occupancy")
public class OccupancyController {

    private final OccupancyService occupancyService;

    @GetMapping
    public ResponseEntity<List<OccupancyResponseDto>> list() {
        return ResponseEntity.ok(occupancyService.listOccupanciesForOwner());
    }

    @PostMapping
    public ResponseEntity<OccupancyResponseDto> create(@Valid @RequestBody OccupancyCreationDto dto) {
        OccupancyResponseDto created = occupancyService.createOccupancy(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OccupancyResponseDto> get(@PathVariable long id) {
        return ResponseEntity.ok(occupancyService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable long id,
            @Valid @RequestBody OccupancyCreationDto dto) {

        return occupancyService.updateOccupancy(id, dto);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> endOccupancy(@PathVariable long id) {

        return occupancyService.endOccupancy(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable long id) {
        return occupancyService.deleteOccupancy(id);
    }
}
