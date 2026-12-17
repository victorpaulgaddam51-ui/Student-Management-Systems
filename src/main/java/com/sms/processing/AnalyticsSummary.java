package com.sms.processing;

import com.sms.model.Student;

import java.util.Map;

/** Statistics shown on the dashboard. */
public record AnalyticsSummary(long totalStudents,
                               double averageCgpa,
                               int departmentCount,
                               Student topper,
                               Map<String, Long> studentsByDepartment,
                               Map<Integer, Long> studentsByYear,
                               Map<String, Long> performanceBands) {
}
