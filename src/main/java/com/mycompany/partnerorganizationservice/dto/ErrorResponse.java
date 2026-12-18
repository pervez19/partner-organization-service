package com.mycompany.partnerorganizationservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * Every error answer. Same fields as authentication-services, plus {@code errors} (field -> message),
 * which is only sent for validation errors so the frontend can show them next to the fields.
 */
@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    private String status;
    private String code;
    private String message;
    private long timestamp; // epoch milliseconds (UTC)
    private Map<String, String> errors;

    public static ErrorResponse of(HttpStatus httpStatus, String message) {
        return of(httpStatus, message, null);
    }

    public static ErrorResponse of(HttpStatus httpStatus, String message, Map<String, String> errors) {
        return new ErrorResponse("error", String.valueOf(httpStatus.value()), message, System.currentTimeMillis(), errors);
    }
}
