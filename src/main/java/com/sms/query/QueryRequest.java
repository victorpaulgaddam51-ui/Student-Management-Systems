package com.sms.query;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** JSON body of POST /api/query. */
public record QueryRequest(
        @NotBlank(message = "Please type a question")
        @Size(max = 200, message = "Question is too long (maximum 200 characters)")
        String question) {
}
