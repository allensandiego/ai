package com.allensandiego.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.allensandiego.ai.domain.EmployerProfile;

public interface EmployerProfileRepository extends JpaRepository<EmployerProfile, Long> {
}