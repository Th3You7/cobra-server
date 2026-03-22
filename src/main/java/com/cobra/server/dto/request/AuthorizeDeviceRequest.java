package com.cobra.server.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;

@Data
public class AuthorizeDeviceRequest {

    // null means lifetime access
    @JsonProperty("expires_at")
    private Instant expiresAt;
}
