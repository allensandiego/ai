package com.allensandiego.ai.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.allensandiego.ai.domain.CandidateProfile;
import com.allensandiego.ai.domain.User;
import com.allensandiego.ai.repository.CandidateProfileRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CandidateProfileService {

    private final CandidateProfileRepository candidateProfileRepository;

    @Transactional(readOnly = true)
    public Optional<CandidateProfile> findByUser(User user) {
        return candidateProfileRepository.findByUserId(user.getId());
    }

    @Transactional
    public CandidateProfile saveProfile(User user, CandidateProfile form) {
        CandidateProfile profile = candidateProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    CandidateProfile created = new CandidateProfile();
                    created.setUser(user);
                    return created;
                });
        profile.setFirstName(form.getFirstName());
        profile.setMiddleName(form.getMiddleName());
        profile.setLastName(form.getLastName());
        profile.setPreferredName(form.getPreferredName());
        profile.setContactEmail(form.getContactEmail());
        profile.setPhoneNumber(form.getPhoneNumber());
        profile.setProfessionalHeadline(form.getProfessionalHeadline());
        profile.setProfessionalSummary(form.getProfessionalSummary());
        profile.setLinkedinUrl(form.getLinkedinUrl());
        profile.setPortfolioUrl(form.getPortfolioUrl());
        profile.setDesiredEmploymentType(form.getDesiredEmploymentType());
        profile.setPreferredWorkplaceType(form.getPreferredWorkplaceType());
        return candidateProfileRepository.save(profile);
    }
}