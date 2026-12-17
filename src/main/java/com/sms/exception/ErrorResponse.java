package com.sms.exception;

import java.time.LocalDateTime;
import java.util.Map;

/** The JSON body returned for every error, so the frontend can show clear messages. */
public record ErrorResponse(LocalDateTime timestamp,
                            int status,
                            String error,
                            String message,
                            Map<String, String> fieldErrors) {
}
