package com.sms.query;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * QUERY HANDLING component (step 1: understand the question).
 *
 * Converts a plain-English question into a QuerySpec using keyword and pattern rules.
 * This is rule-based text processing, NOT machine learning: it understands a fixed set
 * of phrases (see README) and nothing more.
 */
public class SmartQueryInterpreter {

    private static final Pattern YEAR_NUMBER = Pattern.compile("\\byear\\s*([1-4])\\b");

    private static final Pattern MIN_CGPA = Pattern.compile(
            "(?<![a-z])(?:(greater than or equal to|at least|minimum of|minimum|>=)"
                    + "|(above|over|greater than|more than|higher than|>))\\s*(\\d+(?:\\.\\d+)?)(?!\\w)");

    private static final Pattern MAX_CGPA = Pattern.compile(
            "(?<![a-z])(?:(less than or equal to|at most|maximum of|maximum|<=)"
                    + "|(below|under|less than|lower than|<))\\s*(\\d+(?:\\.\\d+)?)(?!\\w)");

    private static final Pattern EXPLICIT_LIMIT =
            Pattern.compile("\\b(?:top|bottom|best|lowest|worst)\\s+(\\d{1,2})\\b");

    private static final Pattern SINGULAR_WORDS =
            Pattern.compile("\\b(topper|highest|lowest|weakest|(?:best|worst|top|bottom) student)\\b");

    private static final Set<String> NAME_STOP_WORDS = Set.of(
            "in", "from", "with", "above", "below", "under", "over", "and", "of", "at",
            "year", "cgpa", "who", "having", "has");

    private static final Map<String, String> DEPARTMENT_ALIASES = new LinkedHashMap<>();

    static {
        DEPARTMENT_ALIASES.put("computer science", "CSE");
        DEPARTMENT_ALIASES.put("information technology", "IT");
        DEPARTMENT_ALIASES.put("electronics", "ECE");
        DEPARTMENT_ALIASES.put("electrical", "EEE");
        DEPARTMENT_ALIASES.put("mechanical", "MECH");
    }

    public QuerySpec interpret(String question, List<String> knownDepartments) {
        String original = question == null ? "" : question.trim();
        String text = original.toLowerCase(Locale.ROOT)
                .replaceAll("[?!,;]", " ")
                .replaceAll("\\s+", " ")
                .trim();

        QuerySpec spec = new QuerySpec();
        spec.setIntent(detectIntent(text));
        if (spec.getIntent() == QueryIntent.TOP || spec.getIntent() == QueryIntent.BOTTOM) {
            spec.setLimit(detectLimit(text));
        }
        spec.setYear(detectYear(text));
        detectCgpa(text, spec);
        spec.setDepartment(detectDepartment(original, text, knownDepartments));
        spec.setNameContains(detectName(text));
        return spec;
    }

    private QueryIntent detectIntent(String text) {
        if (text.contains("how many") || containsWord(text, "count") || text.contains("number of")) {
            return QueryIntent.COUNT;
        }
        if (containsWord(text, "average") || containsWord(text, "avg") || containsWord(text, "mean")) {
            return QueryIntent.AVERAGE;
        }
        if (containsWord(text, "top") || containsWord(text, "topper") || containsWord(text, "toppers")
                || containsWord(text, "best") || containsWord(text, "highest")) {
            return QueryIntent.TOP;
        }
        if (containsWord(text, "bottom") || containsWord(text, "lowest")
                || containsWord(text, "weakest") || containsWord(text, "worst")) {
            return QueryIntent.BOTTOM;
        }
        return QueryIntent.LIST;
    }

    private int detectLimit(String text) {
        Matcher explicit = EXPLICIT_LIMIT.matcher(text);
        if (explicit.find()) {
            int n = Integer.parseInt(explicit.group(1));
            return Math.max(1, Math.min(n, 50));
        }
        return SINGULAR_WORDS.matcher(text).find() ? 1 : 5;
    }

    private Integer detectYear(String text) {
        Matcher number = YEAR_NUMBER.matcher(text);
        if (number.find()) {
            return Integer.valueOf(number.group(1));
        }
        if (containsWord(text, "year")) {
            if (containsWord(text, "first") || containsWord(text, "1st")) return 1;
            if (containsWord(text, "second") || containsWord(text, "2nd")) return 2;
            if (containsWord(text, "third") || containsWord(text, "3rd")) return 3;
            if (containsWord(text, "fourth") || containsWord(text, "4th") || containsWord(text, "final")) return 4;
        }
        return null;
    }

    private void detectCgpa(String text, QuerySpec spec) {
        Matcher min = MIN_CGPA.matcher(text);
        if (min.find()) {
            spec.setMinCgpa(Double.valueOf(min.group(3)));
            spec.setMinInclusive(min.group(1) != null);
        }
        Matcher max = MAX_CGPA.matcher(text);
        if (max.find()) {
            spec.setMaxCgpa(Double.valueOf(max.group(3)));
            spec.setMaxInclusive(max.group(1) != null);
        }
    }

    private String detectDepartment(String original, String text, List<String> departments) {
        if (departments == null) {
            return null;
        }

        String best = null;
        for (String dept : departments) {
            if (dept == null || dept.isBlank()) {
                continue;
            }
            boolean found;
            if (dept.length() <= 2) {
                // very short codes such as "IT" are also normal English words, so be strict
                found = Pattern.compile("(?<![A-Za-z])" + Pattern.quote(dept) + "(?![A-Za-z])").matcher(original).find()
                        || Pattern.compile("\\b(?:in|of|from)\\s+" + Pattern.quote(dept.toLowerCase(Locale.ROOT)) + "\\b")
                        .matcher(text).find();
            } else {
                found = Pattern.compile("(?<![a-z])" + Pattern.quote(dept.toLowerCase(Locale.ROOT)) + "(?![a-z])")
                        .matcher(text).find();
            }
            if (found && (best == null || dept.length() > best.length())) {
                best = dept;
            }
        }
        if (best != null) {
            return best;
        }

        for (Map.Entry<String, String> alias : DEPARTMENT_ALIASES.entrySet()) {
            if (text.contains(alias.getKey())) {
                for (String dept : departments) {
                    if (dept != null && dept.equalsIgnoreCase(alias.getValue())) {
                        return dept;
                    }
                }
            }
        }
        return null;
    }

    private String detectName(String text) {
        int start = -1;
        for (String marker : new String[]{"named ", "called "}) {
            int index = text.indexOf(marker);
            if (index >= 0) {
                start = index + marker.length();
                break;
            }
        }
        if (start < 0) {
            return null;
        }

        StringBuilder name = new StringBuilder();
        for (String token : text.substring(start).split(" ")) {
            if (token.isBlank()) {
                continue;
            }
            if (NAME_STOP_WORDS.contains(token)) {
                break;
            }
            if (name.length() > 0) {
                name.append(' ');
            }
            name.append(token);
        }
        return name.length() == 0 ? null : name.toString();
    }

    private boolean containsWord(String text, String word) {
        return Pattern.compile("\\b" + Pattern.quote(word) + "\\b").matcher(text).find();
    }
}
