package com.cobra.server.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class UserProfileResponse {

    private UUID id;
    private String username;
    private String email;

    @JsonProperty("full_name")
    private String fullName;

    @JsonProperty("is_active")
    private boolean active;

    @JsonProperty("is_admin")
    private boolean admin;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;
}
