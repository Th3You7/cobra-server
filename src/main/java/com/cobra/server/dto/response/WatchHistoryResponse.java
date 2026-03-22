package com.cobra.server.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class WatchHistoryResponse {

    private UUID id;

    @JsonProperty("user_id")
    private UUID userId;

    @JsonProperty("device_id")
    private UUID deviceId;

    @JsonProperty("content_id")
    private String contentId;

    @JsonProperty("content_type")
    private String contentType;

    @JsonProperty("content_name")
    private String contentName;

    @JsonProperty("content_icon")
    private String contentIcon;

    @JsonProperty("source_id")
    private UUID sourceId;

    @JsonProperty("last_position_seconds")
    private int lastPositionSeconds;

    @JsonProperty("total_duration_seconds")
    private Integer totalDurationSeconds;

    @JsonProperty("watched_duration_seconds")
    private int watchedDurationSeconds;

    @JsonProperty("first_watched_at")
    private Instant firstWatchedAt;

    @JsonProperty("last_watched_at")
    private Instant lastWatchedAt;
}
