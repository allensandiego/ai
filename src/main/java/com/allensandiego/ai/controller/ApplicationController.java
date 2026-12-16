package com.allensandiego.ai.controller;

import java.security.Principal;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import com.allensandiego.ai.domain.CandidateProfile;
import com.allensandiego.ai.domain.User;
import com.allensandiego.ai.service.ApplicationService;
import com.allensandiego.ai.service.CandidateProfileService;
import com.allensandiego.ai.service.RegistrationService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/applications")
@PreAuthorize("hasRole('CANDIDATE')")
@RequiredArgsConstructor
public class ApplicationController {

    private final RegistrationService registrationService;
    private final CandidateProfileService candidateProfileService;
    private final ApplicationService applicationService;

    @GetMapping
    public String list(Principal principal, Model model) {
        User user = registrationService.findByUsername(principal.getName());
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        Optional<CandidateProfile> profile = candidateProfileService.findByUser(user);
        if (profile.isEmpty()) {
            return "redirect:/profile?required=1";
        }
        model.addAttribute("applications", applicationService.listFor(profile.get()));
        return "applications/list";
    }
}