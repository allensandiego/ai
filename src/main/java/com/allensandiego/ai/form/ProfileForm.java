package com.allensandiego.ai.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileForm {

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must be at most 100 characters")
    private String firstName;

    @Size(max = 100, message = "Middle name must be at most 100 characters")
    private String middleName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must be at most 100 characters")
    private String lastName;

    @Size(max = 100, message = "Preferred name must be at most 100 characters")
    private String preferredName;

    @NotBlank(message = "Contact email is required")
    @Email(message = "Enter a valid contact email address")
    @Size(max = 255, message = "Contact email must be at most 255 characters")
    private String contactEmail;

    @Pattern(regexp = "(^$|\\+?[0-9][0-9\\s()-]{5,19})", message = "Enter a valid phone number")
    private String phoneNumber;

    @Size(max = 255, message = "Headline must be at most 255 characters")
    private String professionalHeadline;

    @Size(max = 4000, message = "Summary must be at most 4000 characters")
    private String professionalSummary;

    private String linkedinUrl;

    private String portfolioUrl;

    private String desiredEmploymentType;

    private String preferredWorkplaceType;
}