package com.sms.service;

import com.sms.processing.AnalyticsCalculator;
import com.sms.processing.AnalyticsSummary;
import com.sms.repository.StudentRepository;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsService {

    private final StudentRepository repository;
    private final AnalyticsCalculator calculator = new AnalyticsCalculator();

    public AnalyticsService(StudentRepository repository) {
        this.repository = repository;
    }

    public AnalyticsSummary summary() {
        return calculator.summarize(repository.findAll());
    }
}
