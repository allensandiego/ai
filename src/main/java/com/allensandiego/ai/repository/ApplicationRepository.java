package com.allensandiego.ai.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.allensandiego.ai.domain.Application;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByCandidateProfileIdOrderBySubmittedAtDesc(Long candidateProfileId);

    Optional<Application> findByIdAndCandidateProfileId(Long id, Long candidateProfileId);

    boolean existsByCandidateProfileIdAndJobId(Long candidateProfileId, Long jobId);
}