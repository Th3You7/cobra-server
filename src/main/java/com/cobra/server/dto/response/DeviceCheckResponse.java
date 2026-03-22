package com.cobra.server.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class DeviceCheckResponse {

    private boolean authorized;

    @JsonProperty("is_trial")
    private boolean trial;

    @JsonProperty("expires_at")
    private Instant expiresAt;

    private String message;
}
