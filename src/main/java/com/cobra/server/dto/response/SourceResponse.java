package com.cobra.server.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class SourceResponse {

    private UUID id;
    private String type;
    private String name;
    private String url;
    private String username;
    private String password; // decrypted, only returned to owner
    private String scope;

    @JsonProperty("is_global")
    private boolean global;

    @JsonProperty("user_id")
    private UUID userId;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;
}
