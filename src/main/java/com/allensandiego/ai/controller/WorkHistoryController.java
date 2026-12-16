package com.allensandiego.ai.controller;

import java.security.Principal;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import com.allensandiego.ai.domain.CandidateProfile;
import com.allensandiego.ai.domain.User;
import com.allensandiego.ai.domain.WorkExperience;
import com.allensandiego.ai.form.WorkExperienceForm;
import com.allensandiego.ai.service.ExperienceCalculator;
import com.allensandiego.ai.service.RegistrationService;
import com.allensandiego.ai.service.CandidateProfileService;
import com.allensandiego.ai.service.WorkExperienceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/profile/work-history")
@PreAuthorize("hasRole('CANDIDATE')")
@RequiredArgsConstructor
public class WorkHistoryController {

    private final RegistrationService registrationService;
    private final CandidateProfileService candidateProfileService;
    private final WorkExperienceService workExperienceService;
    private final ExperienceCalculator experienceCalculator;

    @GetMapping
    public String list(Principal principal, Model model) {
        Optional<CandidateProfile> profile = findProfile(principal);
        if (profile.isEmpty()) {
            return "redirect:/profile?required=1";
        }
        var records = workExperienceService.listFor(profile.get());
        model.addAttribute("records", records);
        model.addAttribute("experienceSummary",
                experienceCalculator.describe(experienceCalculator.totalExperience(records)));
        return "profile/work-history";
    }

    @GetMapping("/new")
    public String newRecord(Principal principal, Model model) {
        if (findProfile(principal).isEmpty()) {
            return "redirect:/profile?required=1";
        }
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new WorkExperienceForm());
        }
        return "profile/work-history-form";
    }

    @GetMapping("/{id}/edit")
    public String editRecord(@PathVariable Long id, Principal principal, Model model) {
        Optional<CandidateProfile> profile = findProfile(principal);
        if (profile.isEmpty()) {
            return "redirect:/profile?required=1";
        }
        WorkExperience record = workExperienceService.findOwned(id, profile.get())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Work experience not found"));
        WorkExperienceForm form = new WorkExperienceForm();
        form.setId(record.getId());
        form.setEmployerName(record.getEmployerName());
        form.setJobTitle(record.getJobTitle());
        form.setStartDate(record.getStartDate());
        form.setEndDate(record.getEndDate());
        form.setDescription(record.getDescription());
        model.addAttribute("form", form);
        return "profile/work-history-form";
    }

    @PostMapping
    public String saveRecord(Principal principal, @Valid @ModelAttribute("form") WorkExperienceForm form,
                             BindingResult bindingResult) {
        Optional<CandidateProfile> profile = findProfile(principal);
        if (profile.isEmpty()) {
            return "redirect:/profile?required=1";
        }
        if (form.getStartDate() != null && form.getEndDate() != null
                && form.getEndDate().isBefore(form.getStartDate())) {
            bindingResult.rejectValue("endDate", "invalid.range", "End date must not be before the start date");
        }
        if (bindingResult.hasErrors()) {
            return "profile/work-history-form";
        }

        WorkExperience record = new WorkExperience();
        record.setId(form.getId());
        record.setEmployerName(form.getEmployerName().trim());
        record.setJobTitle(form.getJobTitle().trim());
        record.setStartDate(form.getStartDate());
        record.setEndDate(form.getEndDate());
        record.setDescription(form.getDescription());
        workExperienceService.save(profile.get(), record);
        return "redirect:/profile/work-history?saved=1";
    }

    @PostMapping("/{id}/delete")
    public String deleteRecord(@PathVariable Long id, Principal principal) {
        Optional<CandidateProfile> profile = findProfile(principal);
        if (profile.isEmpty()) {
            return "redirect:/profile?required=1";
        }
        workExperienceService.deleteOwned(id, profile.get());
        return "redirect:/profile/work-history?deleted=1";
    }

    private Optional<CandidateProfile> findProfile(Principal principal) {
        User user = registrationService.findByUsername(principal.getName());
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return candidateProfileService.findByUser(user);
    }
}