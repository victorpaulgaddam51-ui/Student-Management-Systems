package com.sms.query;

import com.sms.model.Student;

import java.util.List;

/** The reply to a question: a sentence, how it was understood, and the matching students. */
public record QueryResponse(String question,
                            String interpretedAs,
                            String answer,
                            int matchCount,
                            List<Student> students) {
}
