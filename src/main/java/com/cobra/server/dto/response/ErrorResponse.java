package com.cobra.server.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class ErrorResponse {

    private String error;
    private String message;
    private Instant timestamp;
}
