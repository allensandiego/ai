package com.allensandiego.ai.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.allensandiego.ai.domain.CandidateAddress;

public interface CandidateAddressRepository extends JpaRepository<CandidateAddress, Long> {

    List<CandidateAddress> findByCandidateProfileIdOrderByIdAsc(Long candidateProfileId);

    Optional<CandidateAddress> findByIdAndCandidateProfileId(Long id, Long candidateProfileId);

    @Modifying
    @Query("update CandidateAddress a set a.primaryAddress = false where a.candidateProfile.id = :profileId")
    void clearPrimaryFlags(@Param("profileId") Long profileId);
}