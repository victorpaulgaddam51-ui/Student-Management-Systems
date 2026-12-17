package com.sms.ingestion;

import com.sms.model.Student;

/** One successfully parsed CSV data row together with its line number in the file. */
public record ParsedRow(int lineNumber, Student student) {
}
