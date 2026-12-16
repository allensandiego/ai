package com.allensandiego.ai.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.allensandiego.ai.domain.WorkExperience;

public interface WorkExperienceRepository extends JpaRepository<WorkExperience, Long> {

    List<WorkExperience> findByCandidateProfileIdOrderByStartDateDesc(Long candidateProfileId);

    Optional<WorkExperience> findByIdAndCandidateProfileId(Long id, Long candidateProfileId);
}