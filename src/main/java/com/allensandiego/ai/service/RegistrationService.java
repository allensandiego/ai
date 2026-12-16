package com.allensandiego.ai.service;

import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.allensandiego.ai.domain.Role;
import com.allensandiego.ai.domain.User;
import com.allensandiego.ai.repository.RoleRepository;
import com.allensandiego.ai.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    public static final String CANDIDATE_ROLE = "ROLE_CANDIDATE";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User registerCandidate(String username, String rawPassword) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setEnabled(true);
        Role candidateRole = roleRepository.findByCode(CANDIDATE_ROLE)
                .orElseThrow(() -> new IllegalStateException("Candidate role is not seeded"));
        user.setRoles(Set.of(candidateRole));
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
}