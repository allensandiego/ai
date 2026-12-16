package com.allensandiego.ai.service;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.allensandiego.ai.domain.CandidateAddress;
import com.allensandiego.ai.domain.CandidateProfile;
import com.allensandiego.ai.repository.CandidateAddressRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CandidateAddressService {

    private final CandidateAddressRepository addressRepository;

    @Transactional(readOnly = true)
    public List<CandidateAddress> listFor(CandidateProfile profile) {
        return addressRepository.findByCandidateProfileIdOrderByIdAsc(profile.getId());
    }

    @Transactional(readOnly = true)
    public Optional<CandidateAddress> findOwned(Long id, CandidateProfile profile) {
        return addressRepository.findByIdAndCandidateProfileId(id, profile.getId());
    }

    @Transactional
    public CandidateAddress save(CandidateProfile profile, CandidateAddress form) {
        CandidateAddress address;
        if (form.getId() != null) {
            address = addressRepository.findByIdAndCandidateProfileId(form.getId(), profile.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Address not found"));
        } else {
            address = new CandidateAddress();
            address.setCandidateProfile(profile);
        }
        if (form.isPrimaryAddress() && !address.isPrimaryAddress()) {
            addressRepository.clearPrimaryFlags(profile.getId());
        }
        address.setAddressType(form.getAddressType());
        address.setLabel(form.getLabel());
        address.setAddressLine1(form.getAddressLine1());
        address.setAddressLine2(form.getAddressLine2());
        address.setLocality(form.getLocality());
        address.setAdministrativeArea(form.getAdministrativeArea());
        address.setPostalCode(form.getPostalCode());
        address.setCountryCode(form.getCountryCode());
        address.setPrimaryAddress(form.isPrimaryAddress());
        return addressRepository.save(address);
    }

    @Transactional
    public void deleteOwned(Long id, CandidateProfile profile) {
        CandidateAddress address = addressRepository.findByIdAndCandidateProfileId(id, profile.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Address not found"));
        addressRepository.delete(address);
    }
}