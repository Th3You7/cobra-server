package com.cobra.server.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminSourceRequest {

    @NotBlank
    @Size(max = 10)
    private String type; // m3u or xtream

    @Size(max = 100)
    private String name;

    @NotBlank
    @Size(max = 500)
    private String url;

    @Size(max = 100)
    private String username;

    @Size(max = 100)
    private String password;

    @JsonProperty("is_global")
    private Boolean global;
}
