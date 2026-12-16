package com.allensandiego.ai.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.allensandiego.ai.domain.Job;
import com.allensandiego.ai.domain.JobStatus;

public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {

    Optional<Job> findByIdAndStatus(Long id, JobStatus status);

    List<Job> findByEmployerProfileIdAndStatusOrderByIdDesc(Long employerProfileId, JobStatus status);
}