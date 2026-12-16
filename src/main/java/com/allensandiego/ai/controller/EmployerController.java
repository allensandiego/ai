package com.allensandiego.ai.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import com.allensandiego.ai.repository.EmployerProfileRepository;
import com.allensandiego.ai.service.JobService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/employers")
@RequiredArgsConstructor
public class EmployerController {

    private final EmployerProfileRepository employerProfileRepository;
    private final JobService jobService;

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        var employer = employerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employer not found"));
        model.addAttribute("employer", employer);
        model.addAttribute("jobs", jobService.listPublishedByEmployer(employer.getId()));
        return "employers/detail";
    }
}