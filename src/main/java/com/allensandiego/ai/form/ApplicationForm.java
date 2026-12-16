package com.allensandiego.ai.form;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplicationForm {

    @Size(max = 8000, message = "Cover letter must be at most 8000 characters")
    private String coverLetter;

    @DecimalMin(value = "0.0", inclusive = true, message = "Expected salary amount must be zero or positive")
    private BigDecimal expectedSalaryAmount;

    @Size(max = 3, message = "Currency code must be at most 3 characters")
    private String expectedSalaryCurrency;

    private String expectedSalaryPeriod;
}