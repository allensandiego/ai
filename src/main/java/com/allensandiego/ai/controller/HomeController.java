package com.allensandiego.ai.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.allensandiego.ai.domain.CandidateProfile;
import com.allensandiego.ai.domain.User;
import com.allensandiego.ai.service.ApplicationService;
import com.allensandiego.ai.service.CandidateProfileService;
import com.allensandiego.ai.service.ExperienceCalculator;
import com.allensandiego.ai.service.RegistrationService;
import com.allensandiego.ai.service.WorkExperienceService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final RegistrationService registrationService;
    private final CandidateProfileService candidateProfileService;
    private final WorkExperienceService workExperienceService;
    private final ApplicationService applicationService;
    private final ExperienceCalculator experienceCalculator;

    @GetMapping("/")
    public String home() {
        return "redirect:/jobs";
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        User user = registrationService.findByUsername(principal.getName());
        boolean admin = hasRole(user, "ROLE_ADMIN");
        boolean candidate = hasRole(user, "ROLE_CANDIDATE");
        model.addAttribute("admin", admin);
        model.addAttribute("candidate", candidate);

        if (candidate) {
            CandidateProfile profile = candidateProfileService.findByUser(user).orElse(null);
            model.addAttribute("profile", profile);
            if (profile != null) {
                var workHistory = workExperienceService.listFor(profile);
                model.addAttribute("experienceSummary", experienceCalculator.describe(
                        experienceCalculator.totalExperience(workHistory)));
                model.addAttribute("recentApplications",
                        applicationService.listFor(profile).stream().limit(5).toList());
            }
        }
        return "dashboard";
    }

    private boolean hasRole(User user, String roleCode) {
        if (user == null) {
            return false;
        }
        List<String> codes = user.getRoles().stream().map(role -> role.getCode()).toList();
        return codes.contains(roleCode);
    }
}