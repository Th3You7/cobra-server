package com.cobra.server.controller;

import com.cobra.server.config.CobraPrincipal;
import com.cobra.server.dto.request.WatchHistoryRequest;
import com.cobra.server.dto.response.WatchHistoryResponse;
import com.cobra.server.service.WatchHistoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class WatchHistoryController {

    private final WatchHistoryService watchHistoryService;

    @GetMapping
    public ResponseEntity<Page<WatchHistoryResponse>> getHistory(
            @AuthenticationPrincipal CobraPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(watchHistoryService.getHistory(principal.getUserId(), pageable));
    }

    @PostMapping
    public ResponseEntity<WatchHistoryResponse> upsertHistory(
            @AuthenticationPrincipal CobraPrincipal principal,
            @Valid @RequestBody WatchHistoryRequest request) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(watchHistoryService.upsertHistory(principal.getUserId(), request));
    }

    @DeleteMapping("/{contentId}")
    public ResponseEntity<Void> deleteEntry(
            @AuthenticationPrincipal CobraPrincipal principal,
            @PathVariable String contentId,
            @RequestParam(required = false) UUID sourceId) {
        watchHistoryService.deleteEntry(principal.getUserId(), contentId, sourceId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clearAll(@AuthenticationPrincipal CobraPrincipal principal) {
        watchHistoryService.clearAll(principal.getUserId());
        return ResponseEntity.noContent().build();
    }
}
