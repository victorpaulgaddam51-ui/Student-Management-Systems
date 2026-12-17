package com.sms.ingestion;

import java.util.List;

/** Summary shown to the user after a CSV import. */
public record ImportResult(int totalRows, int imported, int skipped, List<String> errors) {
}
