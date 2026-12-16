package com.allensandiego.ai.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.allensandiego.ai.domain.Application;
import com.allensandiego.ai.domain.CandidateProfile;
import com.allensandiego.ai.domain.Job;
import com.allensandiego.ai.domain.JobStatus;
import com.allensandiego.ai.domain.SalaryPeriod;
import com.allensandiego.ai.repository.ApplicationRepository;
import com.allensandiego.ai.repository.JobRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;

    @Transactional(readOnly = true)
    public List<Application> listFor(CandidateProfile profile) {
        return applicationRepository.findByCandidateProfileIdOrderBySubmittedAtDesc(profile.getId());
    }

    @Transactional(readOnly = true)
    public Optional<Application> findOwned(Long id, CandidateProfile profile) {
        return applicationRepository.findByIdAndCandidateProfileId(id, profile.getId());
    }

    @Transactional
    public Application apply(CandidateProfile profile, Long jobId, String coverLetter,
                             BigDecimal expectedSalaryAmount, String expectedSalaryCurrency,
                             SalaryPeriod expectedSalaryPeriod) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        if (job.getStatus() != JobStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This job is no longer open for applications");
        }
        if (applicationRepository.existsByCandidateProfileIdAndJobId(profile.getId(), jobId)) {
            throw new DuplicateApplicationException("You have already applied to this job");
        }
        validateCompensation(expectedSalaryAmount, expectedSalaryCurrency, expectedSalaryPeriod);

        Application application = new Application();
        application.setCandidateProfile(profile);
        application.setJob(job);
        application.setCoverLetter(coverLetter);
        application.setExpectedSalaryAmount(expectedSalaryAmount);
        application.setExpectedSalaryCurrency(expectedSalaryCurrency);
        application.setExpectedSalaryPeriod(expectedSalaryPeriod);
        application.setStatus("SUBMITTED");
        application.setSubmittedAt(LocalDateTime.now());
        return applicationRepository.save(application);
    }

    private void validateCompensation(BigDecimal amount, String currency, SalaryPeriod period) {
        boolean hasAmount = amount != null;
        boolean hasCurrency = currency != null && !currency.isBlank();
        boolean hasPeriod = period != null;
        if (!hasAmount && (hasCurrency || hasPeriod)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Expected compensation must include an amount when currency or pay period is provided");
        }
        if (hasAmount && (!hasCurrency || !hasPeriod)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Expected compensation requires a valid ISO 4217 currency code and pay period");
        }
    }

    public static class DuplicateApplicationException extends RuntimeException {

        public DuplicateApplicationException(String message) {
            super(message);
        }
    }
}