package com.pulse.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pulse.entity.Listener;

public interface ListenerRepository extends JpaRepository<Listener, Long> {
	Optional<Listener> findByName(String name);
}
