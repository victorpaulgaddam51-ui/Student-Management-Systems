package com.sms.query;

import com.sms.model.Student;

import java.util.List;
import java.util.Locale;

/**
 * RESPONSE GENERATION component.
 * Turns the matching students into a clear sentence for the user (template based).
 */
public class QueryResponseGenerator {

    private static final int MAX_STUDENTS_SHOWN = 100;

    public QueryResponse generate(String question, QuerySpec spec, List<Student> matches) {
        int count = matches.size();
        List<String> filters = spec.describeFilters();
        String scope = filters.isEmpty() ? "" : " (" + String.join(", ", filters) + ")";

        String answer;
        List<Student> shown;

        switch (spec.getIntent()) {
            case COUNT -> {
                answer = (count == 1 ? "There is 1 student" : "There are " + count + " students")
                        + " matching your question" + scope + ".";
                shown = limit(matches, MAX_STUDENTS_SHOWN);
            }
            case AVERAGE -> {
                if (count == 0) {
                    answer = "No students match your question" + scope + ", so there is no average to show.";
                } else {
                    double average = matches.stream().mapToDouble(Student::getCgpa).average().orElse(0.0);
                    answer = "The average CGPA of the "
                            + (count == 1 ? "1 matching student" : count + " matching students")
                            + " is " + String.format(Locale.ROOT, "%.2f", average) + scope + ".";
                }
                shown = limit(matches, MAX_STUDENTS_SHOWN);
            }
            case TOP, BOTTOM -> {
                shown = limit(matches, spec.getLimit());
                if (shown.isEmpty()) {
                    answer = "No students match your question" + scope + ".";
                } else {
                    String heading = spec.getIntent() == QueryIntent.TOP ? "Top" : "Lowest";
                    String title = shown.size() == 1
                            ? heading + " student by CGPA: "
                            : heading + " " + shown.size() + " students by CGPA: ";
                    StringBuilder sb = new StringBuilder(title);
                    for (int i = 0; i < shown.size(); i++) {
                        Student s = shown.get(i);
                        if (i > 0) {
                            sb.append(", ");
                        }
                        sb.append(s.getName()).append(" (")
                                .append(String.format(Locale.ROOT, "%.2f", s.getCgpa())).append(')');
                    }
                    answer = sb + scope + ".";
                }
            }
            default -> {
                answer = count == 0
                        ? "No students match your question" + scope + "."
                        : "Found " + count + (count == 1 ? " student" : " students") + scope + ".";
                shown = limit(matches, MAX_STUDENTS_SHOWN);
            }
        }

        return new QueryResponse(question, spec.summary(), answer, count, shown);
    }

    private List<Student> limit(List<Student> students, int max) {
        return students.size() <= max ? students : students.subList(0, max);
    }
}
