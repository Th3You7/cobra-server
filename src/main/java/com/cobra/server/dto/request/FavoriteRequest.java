package com.cobra.server.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.UUID;

@Data
public class FavoriteRequest {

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
}
