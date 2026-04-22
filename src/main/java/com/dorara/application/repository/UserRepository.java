package com.dorara.application.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dorara.application.entity.User;

public interface UserRepository extends JpaRepository<User, Long>{
	Optional<User> findByEmail(String email);
}
