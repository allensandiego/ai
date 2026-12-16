package com.allensandiego.ai.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.allensandiego.ai.domain.WorkExperience;
import com.allensandiego.ai.service.ExperienceCalculator.ExperienceSummary;

class ExperienceCalculatorTest {

    private final ExperienceCalculator calculator = new ExperienceCalculator();

    @Test
    void emptyRecordsHaveNoExperience() {
        ExperienceSummary summary = calculator.totalExperience(List.of());

        assertTrue(summary.isEmpty());
        assertEquals(new ExperienceSummary(0, 0), summary);
        assertEquals("No work experience recorded", calculator.describe(summary));
    }

    @Test
    void singleFullYearRecordIsOneYear() {
        WorkExperience record = record(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31));

        ExperienceSummary summary = calculator.totalExperience(List.of(record));

        assertEquals(new ExperienceSummary(1, 0), summary);
        assertFalse(summary.isEmpty());
    }

    @Test
    void overlappingRecordsAreMergedWithoutDoubleCounting() {
        WorkExperience first = record(LocalDate.of(2020, 1, 1), LocalDate.of(2020, 6, 30));
        WorkExperience second = record(LocalDate.of(2020, 3, 1), LocalDate.of(2020, 12, 31));
        WorkExperience union = record(LocalDate.of(2020, 1, 1), LocalDate.of(2020, 12, 31));

        assertEquals(calculator.totalExperience(List.of(union)),
                calculator.totalExperience(List.of(first, second)));
    }

    @Test
    void adjacentRecordsAreMerged() {
        WorkExperience first = record(LocalDate.of(2020, 1, 1), LocalDate.of(2020, 6, 30));
        WorkExperience second = record(LocalDate.of(2020, 6, 30), LocalDate.of(2020, 12, 31));
        WorkExperience union = record(LocalDate.of(2020, 1, 1), LocalDate.of(2020, 12, 31));

        assertEquals(calculator.totalExperience(List.of(union)),
                calculator.totalExperience(List.of(first, second)));
    }

    @Test
    void disjointRecordsAreSummed() {
        WorkExperience first = record(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 3, 31));
        WorkExperience second = record(LocalDate.of(2024, 6, 1), LocalDate.of(2024, 8, 31));

        ExperienceSummary combined = calculator.totalExperience(List.of(first, second));
        ExperienceSummary firstAlone = calculator.totalExperience(List.of(first));
        ExperienceSummary secondAlone = calculator.totalExperience(List.of(second));

        assertEquals(new ExperienceSummary(0, 6), combined);
        assertTrue(combined.years() + combined.months() > firstAlone.years() + firstAlone.months());
        assertTrue(combined.years() + combined.months() > secondAlone.years() + secondAlone.months());
    }

    @Test
    void nullEndDateIsTreatedAsToday() {
        LocalDate start = LocalDate.now().minusYears(1).minusDays(10);
        WorkExperience ongoing = record(start, null);

        ExperienceSummary summary = calculator.totalExperience(List.of(ongoing));

        assertFalse(summary.isEmpty());
        assertTrue(summary.years() >= 1);
    }

    @Test
    void recordsWithoutStartDateAreIgnored() {
        WorkExperience valid = record(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31));
        WorkExperience invalid = record(null, LocalDate.of(2025, 1, 1));

        assertEquals(calculator.totalExperience(List.of(valid)),
                calculator.totalExperience(List.of(valid, invalid)));
    }

    @Test
    void recordsEndingBeforeTheyStartAreIgnored() {
        WorkExperience valid = record(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31));
        WorkExperience inverted = record(LocalDate.of(2025, 6, 1), LocalDate.of(2025, 1, 1));

        assertEquals(calculator.totalExperience(List.of(valid)),
                calculator.totalExperience(List.of(valid, inverted)));
    }

    @Test
    void describeFormatsYearsAndMonths() {
        assertEquals("No work experience recorded",
                calculator.describe(new ExperienceSummary(0, 0)));
        assertEquals("1 year 1 month", calculator.describe(new ExperienceSummary(1, 1)));
        assertEquals("2 years 3 months", calculator.describe(new ExperienceSummary(2, 3)));
        assertEquals("5 years", calculator.describe(new ExperienceSummary(5, 0)));
    }

    private static WorkExperience record(LocalDate start, LocalDate end) {
        WorkExperience experience = new WorkExperience();
        experience.setStartDate(start);
        experience.setEndDate(end);
        return experience;
    }

}