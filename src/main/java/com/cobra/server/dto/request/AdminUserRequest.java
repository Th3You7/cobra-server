package com.cobra.server.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminUserRequest {

    @Size(min = 3, max = 50)
    private String username;

    @Size(min = 6, max = 100)
    private String password;

    @Email
    @Size(max = 255)
    private String email;

    @Size(max = 100)
    private String fullName;

    @JsonProperty("is_admin")
    private Boolean admin;

    @JsonProperty("is_active")
    private Boolean active;
}
