package com.cobra.server.config;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class CobraPrincipal {

    private final UUID userId;
    private final String username;
    private final boolean admin;
}
