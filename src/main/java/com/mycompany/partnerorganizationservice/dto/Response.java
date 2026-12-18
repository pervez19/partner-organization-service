package com.mycompany.partnerorganizationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/** Every successful answer: {@code { "status": "success", "message": ..., "data": ... }} (same as authentication-services). */
@Data
@AllArgsConstructor
public class Response<R> {
    private String status;
    private String message;
    private R data;

    public static <R> Response<R> success(String message, R data) {
        return new Response<>("success", message, data);
    }
}
