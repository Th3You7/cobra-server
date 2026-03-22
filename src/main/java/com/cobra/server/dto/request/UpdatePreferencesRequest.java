package com.cobra.server.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class UpdatePreferencesRequest {

    @JsonProperty("auto_play")
    private Boolean autoPlay;

    @JsonProperty("preferred_quality")
    private String preferredQuality;

    @JsonProperty("buffer_duration_seconds")
    private Integer bufferDurationSeconds;

    private String theme;
    private String language;
}
