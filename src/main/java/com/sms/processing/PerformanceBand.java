package com.sms.processing;

/** Groups a CGPA into a readable performance band. */
public enum PerformanceBand {
    OUTSTANDING("Outstanding (9.0 and above)"),
    EXCELLENT("Excellent (8.0 to 8.99)"),
    GOOD("Good (7.0 to 7.99)"),
    AVERAGE("Average (6.0 to 6.99)"),
    NEEDS_IMPROVEMENT("Needs improvement (below 6.0)");

    private final String label;

    PerformanceBand(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static PerformanceBand of(double cgpa) {
        if (cgpa >= 9.0) return OUTSTANDING;
        if (cgpa >= 8.0) return EXCELLENT;
        if (cgpa >= 7.0) return GOOD;
        if (cgpa >= 6.0) return AVERAGE;
        return NEEDS_IMPROVEMENT;
    }
}
