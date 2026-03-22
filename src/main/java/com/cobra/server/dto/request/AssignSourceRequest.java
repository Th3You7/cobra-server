package com.cobra.server.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class AssignSourceRequest {

    @NotEmpty
    private List<UUID> deviceIds;
}
