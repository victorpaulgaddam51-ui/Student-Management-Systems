package com.sms.service;

import com.sms.exception.BadRequestException;
import com.sms.exception.DuplicateResourceException;
import com.sms.ingestion.CsvStudentParser;
import com.sms.ingestion.ImportResult;
import com.sms.ingestion.ParseResult;
import com.sms.ingestion.ParsedRow;
import com.sms.model.Student;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Connects the CSV parser (ingestion) to validation and the student service (storage). */
@Service
public class ImportService {

    private final StudentService studentService;
    private final Validator validator;
    private final CsvStudentParser parser = new CsvStudentParser();

    public ImportService(StudentService studentService, Validator validator) {
        this.studentService = studentService;
        this.validator = validator;
    }

    public ImportResult importCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please choose a CSV file that is not empty");
        }

        ParseResult parsed;
        try {
            parsed = parser.parse(file.getInputStream());
        } catch (IOException e) {
            throw new BadRequestException("The file could not be read");
        }

        List<String> errors = new ArrayList<>(parsed.errors());
        int imported = 0;

        for (ParsedRow row : parsed.rows()) {
            Student student = row.student();
            studentService.normalize(student);

            Set<ConstraintViolation<Student>> violations = validator.validate(student);
            if (!violations.isEmpty()) {
                String message = violations.stream()
                        .map(ConstraintViolation::getMessage)
                        .sorted()
                        .collect(Collectors.joining("; "));
                errors.add("Line " + row.lineNumber() + ": " + message);
                continue;
            }

            try {
                studentService.create(student);
                imported++;
            } catch (DuplicateResourceException e) {
                errors.add("Line " + row.lineNumber() + ": " + e.getMessage());
            }
        }

        return new ImportResult(parsed.totalRows(), imported, parsed.totalRows() - imported, errors);
    }
}
