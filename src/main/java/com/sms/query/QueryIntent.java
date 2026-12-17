package com.sms.query;

/** What the user wants to know. */
public enum QueryIntent {
    LIST,       // "show students in CSE"
    COUNT,      // "how many students in year 2"
    AVERAGE,    // "average cgpa of ECE"
    TOP,        // "top 3 students"
    BOTTOM      // "lowest 5 students"
}
