package com.sms.processing;

import com.sms.model.Student;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * DATA PROCESSING component.
 * Turns a list of students into dashboard statistics. Pure Java (no Spring, no database),
 * so it can be tested with a plain list of students.
 */
public class AnalyticsCalculator {

    public AnalyticsSummary summarize(List<Student> students) {
        long total = students.size();

        double average = students.stream().mapToDouble(Student::getCgpa).average().orElse(0.0);
        average = Math.round(average * 100.0) / 100.0;

        // highest CGPA; if there is a tie, the smaller roll number wins
        Student topper = students.stream()
                .max(Comparator.comparing(Student::getCgpa)
                        .thenComparing(Student::getRollNo, String.CASE_INSENSITIVE_ORDER.reversed()))
                .orElse(null);

        Map<String, Long> byDepartment = students.stream()
                .collect(Collectors.groupingBy(Student::getDepartment, TreeMap::new, Collectors.counting()));

        Map<Integer, Long> byYear = students.stream()
                .collect(Collectors.groupingBy(Student::getYearOfStudy, TreeMap::new, Collectors.counting()));

        Map<String, Long> bands = new LinkedHashMap<>();
        for (PerformanceBand band : PerformanceBand.values()) {
            bands.put(band.getLabel(), 0L);
        }
        for (Student student : students) {
            bands.merge(PerformanceBand.of(student.getCgpa()).getLabel(), 1L, Long::sum);
        }

        return new AnalyticsSummary(total, average, byDepartment.size(), topper, byDepartment, byYear, bands);
    }
}
