package com.mycompany.partnerorganizationservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * Every error answer. Same fields as authentication-services, plus {@code errors} (field -> message),
 * which is only sent for validation errors so the frontend can show them next to the fields.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        String status,
        String code,
        String message,
        long timestamp, // epoch milliseconds (UTC)
        Map<String, String> errors
) {
    public static ErrorResponse of(HttpStatus httpStatus, String message) {
        return of(httpStatus, message, null);
    }

    public static ErrorResponse of(HttpStatus httpStatus, String message, Map<String, String> errors) {
        return new ErrorResponse("error", String.valueOf(httpStatus.value()), message, System.currentTimeMillis(), errors);
    }
}
