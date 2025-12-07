package com.shery.digiledger.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.shery.digiledger.model.Room;

public interface RoomRepository extends JpaRepository<Room, Long> {

	
	Optional<Room> findByIdAndOwnerId(Long id, Long ownerId);

    List<Room> findByOwnerId(Long ownerId);
	
	@EntityGraph(attributePaths = {"owner.user"})
    Optional<Room> findById(Long id);
}
