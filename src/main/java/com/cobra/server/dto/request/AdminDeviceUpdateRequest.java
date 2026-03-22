package com.cobra.server.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class AdminDeviceUpdateRequest {

    @JsonProperty("is_authorized")
    private Boolean authorized;

    @JsonProperty("expires_at")
    private Instant expiresAt;

    @JsonProperty("authorization_note")
    private String authorizationNote;

    @JsonProperty("user_id")
    private UUID userId;
}
