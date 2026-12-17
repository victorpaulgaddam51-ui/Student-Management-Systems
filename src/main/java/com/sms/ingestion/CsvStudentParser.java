package com.sms.ingestion;

import com.sms.model.Student;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * DATA INGESTION component.
 * Reads a CSV file and converts each row into a Student object. It knows nothing about
 * Spring or the database, so it is easy to test and to replace (for example with an Excel reader).
 *
 * Expected header (any order, case and spaces ignored):
 *   rollNo, name, email, department, yearOfStudy, cgpa, phone (phone is optional)
 */
public class CsvStudentParser {

    private static final List<String> REQUIRED = List.of("rollno", "name", "email", "department", "yearofstudy", "cgpa");

    private static final Map<String, String> ALIASES = Map.of(
            "roll", "rollno",
            "rollnumber", "rollno",
            "dept", "department",
            "year", "yearofstudy",
            "mobile", "phone",
            "phonenumber", "phone");

    public ParseResult parse(InputStream input) throws IOException {
        List<ParsedRow> rows = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int totalRows = 0;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            Map<String, Integer> columns = null;
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);   // remove the byte-order mark Excel adds
                }
                if (line.isBlank()) {
                    continue;
                }

                if (columns == null) {
                    columns = mapHeader(splitLine(line));
                    List<String> missing = new ArrayList<>();
                    for (String required : REQUIRED) {
                        if (!columns.containsKey(required)) {
                            missing.add(required);
                        }
                    }
                    if (!missing.isEmpty()) {
                        errors.add("Line " + lineNumber + ": missing required column(s): " + String.join(", ", missing));
                        break;
                    }
                    continue;
                }

                totalRows++;
                parseRow(lineNumber, splitLine(line), columns, rows, errors);
            }

            if (columns == null) {
                errors.add("The file is empty");
            }
        }
        return new ParseResult(rows, errors, totalRows);
    }

    private void parseRow(int lineNumber, List<String> values, Map<String, Integer> columns,
                          List<ParsedRow> rows, List<String> errors) {
        String yearText = value(values, columns, "yearofstudy");
        String cgpaText = value(values, columns, "cgpa");

        Integer year;
        try {
            year = Integer.valueOf(yearText);
        } catch (NumberFormatException e) {
            errors.add("Line " + lineNumber + ": year of study '" + yearText + "' is not a whole number");
            return;
        }

        Double cgpa;
        try {
            cgpa = Double.valueOf(cgpaText);
        } catch (NumberFormatException e) {
            errors.add("Line " + lineNumber + ": CGPA '" + cgpaText + "' is not a number");
            return;
        }

        String phone = value(values, columns, "phone");
        Student student = new Student(
                value(values, columns, "rollno"),
                value(values, columns, "name"),
                value(values, columns, "email"),
                value(values, columns, "department"),
                year,
                cgpa,
                phone.isEmpty() ? null : phone);
        rows.add(new ParsedRow(lineNumber, student));
    }

    private String value(List<String> values, Map<String, Integer> columns, String key) {
        Integer index = columns.get(key);
        if (index == null || index >= values.size()) {
            return "";
        }
        return values.get(index).trim();
    }

    private Map<String, Integer> mapHeader(List<String> headerCells) {
        Map<String, Integer> columns = new HashMap<>();
        for (int i = 0; i < headerCells.size(); i++) {
            String key = headerCells.get(i).toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
            key = ALIASES.getOrDefault(key, key);
            columns.putIfAbsent(key, i);
        }
        return columns;
    }

    /** Splits one CSV line; commas inside "double quotes" do not split, and "" means a literal quote. */
    static List<String> splitLine(String line) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                parts.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        parts.add(current.toString().trim());
        return parts;
    }
}
