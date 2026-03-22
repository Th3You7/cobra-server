package com.cobra.server.controller;

import com.cobra.server.config.CobraPrincipal;
import com.cobra.server.dto.request.SourceRequest;
import com.cobra.server.dto.response.SourceResponse;
import com.cobra.server.service.SourceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sources")
@RequiredArgsConstructor
public class SourceController {

    private final SourceService sourceService;

    @GetMapping
    public ResponseEntity<List<SourceResponse>> getSources(
            @AuthenticationPrincipal CobraPrincipal principal,
            @RequestHeader(value = "X-Device-Key", required = false) String deviceKey) {
        return ResponseEntity.ok(sourceService.getSources(principal.getUserId(), deviceKey));
    }

    @PostMapping
    public ResponseEntity<SourceResponse> createSource(
            @AuthenticationPrincipal CobraPrincipal principal,
            @Valid @RequestBody SourceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sourceService.createSource(principal.getUserId(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SourceResponse> updateSource(
            @AuthenticationPrincipal CobraPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody SourceRequest request) {
        return ResponseEntity.ok(
                sourceService.updateSource(id, principal.getUserId(), principal.isAdmin(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSource(
            @AuthenticationPrincipal CobraPrincipal principal,
            @PathVariable UUID id) {
        sourceService.deleteSource(id, principal.getUserId(), principal.isAdmin());
        return ResponseEntity.noContent().build();
    }
}
