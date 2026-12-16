package com.allensandiego.ai.service;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.allensandiego.ai.domain.CandidateProfile;
import com.allensandiego.ai.domain.WorkExperience;
import com.allensandiego.ai.repository.WorkExperienceRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WorkExperienceService {

    private final WorkExperienceRepository workExperienceRepository;

    @Transactional(readOnly = true)
    public List<WorkExperience> listFor(CandidateProfile profile) {
        return workExperienceRepository.findByCandidateProfileIdOrderByStartDateDesc(profile.getId());
    }

    @Transactional(readOnly = true)
    public Optional<WorkExperience> findOwned(Long id, CandidateProfile profile) {
        return workExperienceRepository.findByIdAndCandidateProfileId(id, profile.getId());
    }

    @Transactional
    public WorkExperience save(CandidateProfile profile, WorkExperience form) {
        WorkExperience record;
        if (form.getId() != null) {
            record = workExperienceRepository.findByIdAndCandidateProfileId(form.getId(), profile.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Work experience not found"));
        } else {
            record = new WorkExperience();
            record.setCandidateProfile(profile);
        }
        record.setEmployerName(form.getEmployerName());
        record.setJobTitle(form.getJobTitle());
        record.setStartDate(form.getStartDate());
        record.setEndDate(form.getEndDate());
        record.setDescription(form.getDescription());
        return workExperienceRepository.save(record);
    }

    @Transactional
    public void deleteOwned(Long id, CandidateProfile profile) {
        WorkExperience record = workExperienceRepository.findByIdAndCandidateProfileId(id, profile.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Work experience not found"));
        workExperienceRepository.delete(record);
    }
}