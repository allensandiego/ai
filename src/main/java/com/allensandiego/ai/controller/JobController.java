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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.allensandiego.ai.domain.CandidateProfile;
import com.allensandiego.ai.domain.EmploymentType;
import com.allensandiego.ai.domain.Job;
import com.allensandiego.ai.domain.SalaryPeriod;
import com.allensandiego.ai.domain.User;
import com.allensandiego.ai.form.ApplicationForm;
import com.allensandiego.ai.repository.ApplicationRepository;
import com.allensandiego.ai.service.ApplicationService;
import com.allensandiego.ai.service.CandidateProfileService;
import com.allensandiego.ai.service.JobService;
import com.allensandiego.ai.service.RegistrationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;
    private final ApplicationService applicationService;
    private final CandidateProfileService candidateProfileService;
    private final RegistrationService registrationService;
    private final ApplicationRepository applicationRepository;

    @GetMapping
    public String list(Model model,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String location,
                       @RequestParam(name = "employmentType", required = false) String employmentType) {
        EmploymentType parsedType = null;
        if (employmentType != null && !employmentType.isBlank()) {
            try {
                parsedType = EmploymentType.valueOf(employmentType);
            } catch (IllegalArgumentException e) {
                parsedType = null;
            }
        }
        model.addAttribute("jobs", jobService.searchPublished(keyword, location, parsedType));
        model.addAttribute("keyword", keyword);
        model.addAttribute("location", location);
        model.addAttribute("employmentType", employmentType);
        model.addAttribute("employmentTypes", EmploymentType.values());
        return "jobs/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Principal principal, Model model) {
        Job job = jobService.findPublished(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        model.addAttribute("job", job);

        boolean alreadyApplied = false;
        if (principal != null) {
            User user = registrationService.findByUsername(principal.getName());
            Optional<CandidateProfile> profile = candidateProfileService.findByUser(user);
            alreadyApplied = profile.isPresent()
                    && applicationRepository.existsByCandidateProfileIdAndJobId(profile.get().getId(), id);
        }
        model.addAttribute("alreadyApplied", alreadyApplied);
        return "jobs/detail";
    }

    @GetMapping("/{id}/apply")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String applyForm(@PathVariable Long id, Principal principal, Model model, RedirectAttributes redirectAttributes) {
        Job job = jobService.findPublished(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        User user = registrationService.findByUsername(principal.getName());
        Optional<CandidateProfile> profile = candidateProfileService.findByUser(user);
        if (profile.isEmpty()) {
            redirectAttributes.addFlashAttribute("message",
                    "Complete your candidate profile before applying to jobs.");
            return "redirect:/profile";
        }
        if (applicationRepository.existsByCandidateProfileIdAndJobId(profile.get().getId(), id)) {
            redirectAttributes.addFlashAttribute("message", "You have already applied to this job.");
            return "redirect:/jobs/" + id;
        }
        model.addAttribute("job", job);
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new ApplicationForm());
        }
        return "jobs/apply";
    }

    @PostMapping("/{id}/apply")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String submitApplication(@PathVariable Long id, Principal principal,
                                    @Valid @ModelAttribute("form") ApplicationForm form,
                                    BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        Job job = jobService.findPublished(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        User user = registrationService.findByUsername(principal.getName());
        CandidateProfile profile = candidateProfileService.findByUser(user).orElse(null);
        if (profile == null) {
            redirectAttributes.addFlashAttribute("message",
                    "Complete your candidate profile before applying to jobs.");
            return "redirect:/profile";
        }

        SalaryPeriod period = parseSalaryPeriod(form.getExpectedSalaryPeriod(), bindingResult);
        validateCompensationCompleteness(form, period, bindingResult);

        if (applicationRepository.existsByCandidateProfileIdAndJobId(profile.getId(), id)) {
            bindingResult.reject("duplicate", "You have already applied to this job.");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("job", job);
            return "jobs/apply";
        }

        try {
            applicationService.apply(profile, id, form.getCoverLetter(), form.getExpectedSalaryAmount(),
                    trimToNull(form.getExpectedSalaryCurrency()), period);
        } catch (ApplicationService.DuplicateApplicationException e) {
            bindingResult.reject("duplicate", e.getMessage());
            model.addAttribute("job", job);
            return "jobs/apply";
        }
        redirectAttributes.addFlashAttribute("message", "Your application has been submitted.");
        return "redirect:/applications";
    }

    private SalaryPeriod parseSalaryPeriod(String value, BindingResult bindingResult) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        try {
            return SalaryPeriod.valueOf(trimmed);
        } catch (IllegalArgumentException e) {
            bindingResult.rejectValue("expectedSalaryPeriod", "invalid", "Select a valid pay period");
            return null;
        }
    }

    private void validateCompensationCompleteness(ApplicationForm form, SalaryPeriod period, BindingResult bindingResult) {
        boolean hasAmount = form.getExpectedSalaryAmount() != null;
        boolean hasCurrency = trimToNull(form.getExpectedSalaryCurrency()) != null;
        if (!hasAmount && (hasCurrency || period != null)) {
            bindingResult.reject("compensation",
                    "Expected compensation must include an amount when currency or pay period is provided.");
        } else if (hasAmount && (!hasCurrency || period == null)) {
            bindingResult.rejectValue("expectedSalaryCurrency", "incomplete",
                    "Provide a valid ISO 4217 currency code and pay period with the expected salary amount.");
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}