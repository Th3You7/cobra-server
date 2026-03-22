package com.cobra.server.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class FavoriteResponse {

    private UUID id;

    @JsonProperty("user_id")
    private UUID userId;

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

    @JsonProperty("created_at")
    private Instant createdAt;
}
