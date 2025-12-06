package com.abdur.uber.payload;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiErrorPayload {

    private LocalDateTime timestamp;

    private int statusCode;

    private String errorType;

    private String errorMessage;

    private String requestPath;

    private Map<String, String> validationErrors;
}
