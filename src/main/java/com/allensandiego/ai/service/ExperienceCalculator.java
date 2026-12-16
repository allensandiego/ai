package com.allensandiego.ai.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.allensandiego.ai.domain.WorkExperience;

@Service
public class ExperienceCalculator {

    public record ExperienceSummary(int years, int months) {

        public boolean isEmpty() {
            return years == 0 && months == 0;
        }
    }

    /**
     * Derives total experience from the union of work-experience date intervals.
     * Overlapping or concurrent records are merged so their days are not double-counted.
     * A null end date is treated as today.
     */
    public ExperienceSummary totalExperience(List<WorkExperience> records) {
        LocalDate today = LocalDate.now();
        List<LocalDate[]> intervals = new ArrayList<>();
        for (WorkExperience record : records) {
            if (record.getStartDate() == null) {
                continue;
            }
            LocalDate end = record.getEndDate() != null ? record.getEndDate() : today;
            if (end.isBefore(record.getStartDate())) {
                continue;
            }
            intervals.add(new LocalDate[]{record.getStartDate(), end});
        }
        intervals.sort(Comparator.comparing(interval -> interval[0]));

        long totalDays = 0;
        LocalDate currentStart = null;
        LocalDate currentEnd = null;
        for (LocalDate[] interval : intervals) {
            if (currentStart == null) {
                currentStart = interval[0];
                currentEnd = interval[1];
            } else if (!interval[0].isAfter(currentEnd)) {
                if (interval[1].isAfter(currentEnd)) {
                    currentEnd = interval[1];
                }
            } else {
                totalDays += ChronoUnit.DAYS.between(currentStart, currentEnd) + 1;
                currentStart = interval[0];
                currentEnd = interval[1];
            }
        }
        if (currentStart != null) {
            totalDays += ChronoUnit.DAYS.between(currentStart, currentEnd) + 1;
        }

        int years = (int) (totalDays / 365);
        int months = (int) ((totalDays % 365) / 30);
        return new ExperienceSummary(years, months);
    }

    public String describe(ExperienceSummary summary) {
        if (summary == null || summary.isEmpty()) {
            return "No work experience recorded";
        }
        StringBuilder text = new StringBuilder();
        if (summary.years() > 0) {
            text.append(summary.years()).append(summary.years() == 1 ? " year" : " years");
        }
        if (summary.months() > 0) {
            if (!text.isEmpty()) {
                text.append(' ');
            }
            text.append(summary.months()).append(summary.months() == 1 ? " month" : " months");
        }
        return text.toString();
    }
}