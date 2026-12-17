package com.sms.controller;

import com.sms.ingestion.ImportResult;
import com.sms.service.ImportService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** POST /api/import : upload a CSV file of students. */
@RestController
@RequestMapping("/api/import")
public class ImportController {

    private final ImportService importService;

    public ImportController(ImportService importService) {
        this.importService = importService;
    }

    @PostMapping
    public ImportResult importCsv(@RequestParam("file") MultipartFile file) {
        return importService.importCsv(file);
    }
}
