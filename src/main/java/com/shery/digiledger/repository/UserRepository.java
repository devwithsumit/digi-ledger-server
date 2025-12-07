package com.shery.digiledger.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shery.digiledger.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

	
	Optional<User> findByEmail(String username);
}
