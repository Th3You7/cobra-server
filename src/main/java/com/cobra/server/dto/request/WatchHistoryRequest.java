package com.cobra.server.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.UUID;

@Data
public class WatchHistoryRequest {

    @NotBlank
    @JsonProperty("content_id")
    private String contentId;

    @JsonProperty("content_type")
    private String contentType; // live | movie | series

    @JsonProperty("content_name")
    private String contentName;

    @JsonProperty("content_icon")
    private String contentIcon;

    @JsonProperty("source_id")
    private UUID sourceId;

    @JsonProperty("device_id")
    private UUID deviceId;

    @JsonProperty("last_position_seconds")
    private Integer lastPositionSeconds;

    @JsonProperty("total_duration_seconds")
    private Integer totalDurationSeconds;

    @JsonProperty("watched_duration_seconds")
    private Integer watchedDurationSeconds;
}
