package com.cobra.server.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class AdminDeviceResponse {

    private UUID id;

    @JsonProperty("device_key")
    private String deviceKey;

    @JsonProperty("mac_address")
    private String macAddress;

    @JsonProperty("os_name")
    private String osName;

    @JsonProperty("os_version")
    private String osVersion;

    @JsonProperty("device_model")
    private String deviceModel;

    private String manufacturer;
    private String brand;

    @JsonProperty("app_version")
    private String appVersion;

    @JsonProperty("ip_address")
    private String ipAddress;

    @JsonProperty("is_physical_device")
    private Boolean physicalDevice;

    @JsonProperty("is_authorized")
    private boolean authorized;

    @JsonProperty("authorized_at")
    private Instant authorizedAt;

    @JsonProperty("expires_at")
    private Instant expiresAt;

    @JsonProperty("is_trial")
    private boolean trial;

    @JsonProperty("authorization_note")
    private String authorizationNote;

    @JsonProperty("user_id")
    private UUID userId;

    @JsonProperty("first_seen_at")
    private Instant firstSeenAt;

    @JsonProperty("last_seen_at")
    private Instant lastSeenAt;

    @JsonProperty("created_at")
    private Instant createdAt;
}
