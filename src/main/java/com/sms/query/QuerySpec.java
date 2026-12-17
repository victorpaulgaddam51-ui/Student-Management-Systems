package com.sms.query;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** The structured meaning of a question: an intent plus optional filters. */
public class QuerySpec {

    private QueryIntent intent = QueryIntent.LIST;
    private int limit = 5;
    private String department;
    private Integer year;
    private Double minCgpa;
    private boolean minInclusive;
    private Double maxCgpa;
    private boolean maxInclusive;
    private String nameContains;

    public QueryIntent getIntent() { return intent; }
    public void setIntent(QueryIntent intent) { this.intent = intent; }

    public int getLimit() { return limit; }
    public void setLimit(int limit) { this.limit = limit; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public Double getMinCgpa() { return minCgpa; }
    public void setMinCgpa(Double minCgpa) { this.minCgpa = minCgpa; }

    public boolean isMinInclusive() { return minInclusive; }
    public void setMinInclusive(boolean minInclusive) { this.minInclusive = minInclusive; }

    public Double getMaxCgpa() { return maxCgpa; }
    public void setMaxCgpa(Double maxCgpa) { this.maxCgpa = maxCgpa; }

    public boolean isMaxInclusive() { return maxInclusive; }
    public void setMaxInclusive(boolean maxInclusive) { this.maxInclusive = maxInclusive; }

    public String getNameContains() { return nameContains; }
    public void setNameContains(String nameContains) { this.nameContains = nameContains; }

    /** Human readable filters, e.g. ["department CSE", "year 2", "CGPA above 8"]. */
    public List<String> describeFilters() {
        List<String> filters = new ArrayList<>();
        if (department != null) {
            filters.add("department " + department);
        }
        if (year != null) {
            filters.add("year " + year);
        }
        if (minCgpa != null) {
            filters.add("CGPA " + (minInclusive ? "at least " : "above ") + number(minCgpa));
        }
        if (maxCgpa != null) {
            filters.add("CGPA " + (maxInclusive ? "at most " : "below ") + number(maxCgpa));
        }
        if (nameContains != null) {
            filters.add("name containing '" + nameContains + "'");
        }
        return filters;
    }

    /** One-line description of how the question was understood, shown to the user. */
    public String summary() {
        StringBuilder sb = new StringBuilder(intent.name());
        if (intent == QueryIntent.TOP || intent == QueryIntent.BOTTOM) {
            sb.append(' ').append(limit);
        }
        List<String> filters = describeFilters();
        sb.append(filters.isEmpty() ? " (no filters)" : " where " + String.join(", ", filters));
        return sb.toString();
    }

    private static String number(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }
}
