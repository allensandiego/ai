package com.allensandiego.ai.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.allensandiego.ai.domain.EmploymentType;
import com.allensandiego.ai.domain.Job;
import com.allensandiego.ai.domain.JobStatus;
import com.allensandiego.ai.repository.JobRepository;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;

    @Transactional(readOnly = true)
    public List<Job> searchPublished(String keyword, String location, EmploymentType employmentType) {
        Specification<Job> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), JobStatus.PUBLISHED));
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.toLowerCase(Locale.ROOT).trim() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(root.get("description")), like)));
            }
            if (StringUtils.hasText(location)) {
                String like = "%" + location.toLowerCase(Locale.ROOT).trim() + "%";
                predicates.add(cb.like(cb.lower(root.get("location")), like));
            }
            if (employmentType != null) {
                predicates.add(cb.equal(root.get("employmentType"), employmentType));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return jobRepository.findAll(spec, org.springframework.data.domain.Sort.by(
                org.springframework.data.domain.Sort.Direction.DESC, "publishedAt")
                .and(org.springframework.data.domain.Sort.by("id")));
    }

    @Transactional(readOnly = true)
    public Optional<Job> findPublished(Long id) {
        return jobRepository.findByIdAndStatus(id, JobStatus.PUBLISHED);
    }

    @Transactional(readOnly = true)
    public List<Job> listPublishedByEmployer(Long employerProfileId) {
        return jobRepository.findByEmployerProfileIdAndStatusOrderByIdDesc(employerProfileId, JobStatus.PUBLISHED);
    }
}