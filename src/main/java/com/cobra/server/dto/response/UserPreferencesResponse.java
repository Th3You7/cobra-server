package com.cobra.server.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class UserPreferencesResponse {

    private UUID id;

    @JsonProperty("user_id")
    private UUID userId;

    @JsonProperty("auto_play")
    private boolean autoPlay;

    @JsonProperty("preferred_quality")
    private String preferredQuality;

    @JsonProperty("buffer_duration_seconds")
    private int bufferDurationSeconds;

    private String theme;
    private String language;

    @JsonProperty("updated_at")
    private Instant updatedAt;
}
