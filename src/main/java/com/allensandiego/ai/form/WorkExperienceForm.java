package com.allensandiego.ai.form;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkExperienceForm {

    private Long id;

    @NotBlank(message = "Employer name is required")
    @Size(max = 200, message = "Employer name must be at most 200 characters")
    private String employerName;

    @NotBlank(message = "Job title is required")
    @Size(max = 200, message = "Job title must be at most 200 characters")
    private String jobTitle;

    @NotNull(message = "Start date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @Size(max = 4000, message = "Description must be at most 4000 characters")
    private String description;
}