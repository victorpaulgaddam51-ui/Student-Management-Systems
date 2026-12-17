package com.sms.controller;

import com.sms.query.QueryRequest;
import com.sms.query.QueryResponse;
import com.sms.service.SmartQueryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** POST /api/query : ask a question about the students in plain English. */
@RestController
@RequestMapping("/api/query")
public class QueryController {

    private final SmartQueryService smartQueryService;

    public QueryController(SmartQueryService smartQueryService) {
        this.smartQueryService = smartQueryService;
    }

    @PostMapping
    public QueryResponse ask(@Valid @RequestBody QueryRequest request) {
        return smartQueryService.ask(request.question());
    }
}
