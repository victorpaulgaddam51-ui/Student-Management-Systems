package com.sms.processing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.sms.model.Student;
import java.util.List;
import org.junit.jupiter.api.Test;

class AnalyticsCalculatorTest {

    private final AnalyticsCalculator calculator = new AnalyticsCalculator();

    @Test
    void emptyListGivesZeroes() {
        AnalyticsSummary summary = calculator.summarize(List.of());
        assertEquals(0L, summary.totalStudents());
        assertEquals(0.0, summary.averageCgpa(), 0.0001);
        assertNull(summary.topper());
        assertEquals(0, summary.departmentCount());
    }

    @Test
    void calculatesTotalsAverageAndTopper() {
        List<Student> students = List.of(
                new Student("CSE1", "A", "a@example.com", "CSE", 1, 9.5, null),
                new Student("CSE2", "B", "b@example.com", "CSE", 2, 8.0, null),
                new Student("ECE1", "C", "c@example.com", "ECE", 2, 6.5, null));
        AnalyticsSummary summary = calculator.summarize(students);

        assertEquals(3L, summary.totalStudents());
        assertEquals(8.0, summary.averageCgpa(), 0.0001);
        assertEquals("CSE1", summary.topper().getRollNo());
        assertEquals(2, summary.departmentCount());
        assertEquals(2L, summary.studentsByDepartment().get("CSE"));
        assertEquals(1L, summary.studentsByYear().get(1));
        assertEquals(2L, summary.studentsByYear().get(2));
    }

    @Test
    void tieForTopperGoesToSmallerRollNumber() {
        List<Student> students = List.of(
                new Student("CSE2", "B", "b@example.com", "CSE", 2, 9.0, null),
                new Student("CSE1", "A", "a@example.com", "CSE", 1, 9.0, null));
        assertEquals("CSE1", calculator.summarize(students).topper().getRollNo());
    }

    @Test
    void groupsStudentsIntoPerformanceBands() {
        List<Student> students = List.of(
                new Student("R1", "A", "a@example.com", "CSE", 1, 9.2, null),
                new Student("R2", "B", "b@example.com", "CSE", 1, 8.0, null),
                new Student("R3", "C", "c@example.com", "CSE", 1, 7.99, null),
                new Student("R4", "D", "d@example.com", "CSE", 1, 6.0, null),
                new Student("R5", "E", "e@example.com", "CSE", 1, 5.9, null));
        AnalyticsSummary summary = calculator.summarize(students);

        assertEquals(1L, summary.performanceBands().get(PerformanceBand.OUTSTANDING.getLabel()));
        assertEquals(1L, summary.performanceBands().get(PerformanceBand.EXCELLENT.getLabel()));
        assertEquals(1L, summary.performanceBands().get(PerformanceBand.GOOD.getLabel()));
        assertEquals(1L, summary.performanceBands().get(PerformanceBand.AVERAGE.getLabel()));
        assertEquals(1L, summary.performanceBands().get(PerformanceBand.NEEDS_IMPROVEMENT.getLabel()));
    }
}
