package com.sms.query;

import com.sms.model.Student;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * QUERY HANDLING component (step 2: run the question).
 * Applies the filters of a QuerySpec to a list of students and sorts the matches.
 */
public class QueryEngine {

    public List<Student> filter(QuerySpec spec, List<Student> all) {
        Predicate<Student> matches = s -> true;

        if (spec.getDepartment() != null) {
            String dept = spec.getDepartment();
            matches = matches.and(s -> s.getDepartment().equalsIgnoreCase(dept));
        }
        if (spec.getYear() != null) {
            int year = spec.getYear();
            matches = matches.and(s -> s.getYearOfStudy() == year);
        }
        if (spec.getMinCgpa() != null) {
            double min = spec.getMinCgpa();
            boolean inclusive = spec.isMinInclusive();
            matches = matches.and(s -> inclusive ? s.getCgpa() >= min : s.getCgpa() > min);
        }
        if (spec.getMaxCgpa() != null) {
            double max = spec.getMaxCgpa();
            boolean inclusive = spec.isMaxInclusive();
            matches = matches.and(s -> inclusive ? s.getCgpa() <= max : s.getCgpa() < max);
        }
        if (spec.getNameContains() != null) {
            String part = spec.getNameContains().toLowerCase(Locale.ROOT);
            matches = matches.and(s -> s.getName().toLowerCase(Locale.ROOT).contains(part));
        }

        Comparator<Student> byRollNo = Comparator.comparing(Student::getRollNo, String.CASE_INSENSITIVE_ORDER);
        Comparator<Student> order;
        if (spec.getIntent() == QueryIntent.TOP) {
            order = Comparator.comparing(Student::getCgpa, Comparator.reverseOrder()).thenComparing(byRollNo);
        } else if (spec.getIntent() == QueryIntent.BOTTOM) {
            order = Comparator.comparing(Student::getCgpa).thenComparing(byRollNo);
        } else {
            order = byRollNo;
        }

        return all.stream().filter(matches).sorted(order).toList();
    }
}
