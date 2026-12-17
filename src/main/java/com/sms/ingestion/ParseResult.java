package com.sms.ingestion;

import java.util.List;

/** Output of the CSV parser: rows that could be read, problems found, and the number of data rows seen. */
public record ParseResult(List<ParsedRow> rows, List<String> errors, int totalRows) {
}
