package com.sms.service;

import com.sms.model.Student;
import com.sms.query.QueryEngine;
import com.sms.query.QueryResponse;
import com.sms.query.QueryResponseGenerator;
import com.sms.query.QuerySpec;
import com.sms.query.SmartQueryInterpreter;
import com.sms.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Wires the three query components together:
 * interpreter (understand) -> engine (run) -> generator (reply).
 */
@Service
public class SmartQueryService {

    private final StudentRepository repository;
    private final SmartQueryInterpreter interpreter = new SmartQueryInterpreter();
    private final QueryEngine engine = new QueryEngine();
    private final QueryResponseGenerator generator = new QueryResponseGenerator();

    public SmartQueryService(StudentRepository repository) {
        this.repository = repository;
    }

    public QueryResponse ask(String question) {
        List<String> departments = repository.findDepartments();
        QuerySpec spec = interpreter.interpret(question, departments);
        List<Student> matches = engine.filter(spec, repository.findAll());
        return generator.generate(question, spec, matches);
    }
}
