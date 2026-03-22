package com.cobra.server.controller;

import com.cobra.server.config.CobraPrincipal;
import com.cobra.server.dto.request.FavoriteRequest;
import com.cobra.server.dto.response.FavoriteResponse;
import com.cobra.server.service.FavoriteService;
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
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping
    public ResponseEntity<Page<FavoriteResponse>> getFavorites(
            @AuthenticationPrincipal CobraPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(favoriteService.getFavorites(principal.getUserId(), pageable));
    }

    @PostMapping
    public ResponseEntity<FavoriteResponse> addFavorite(
            @AuthenticationPrincipal CobraPrincipal principal,
            @Valid @RequestBody FavoriteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(favoriteService.addFavorite(principal.getUserId(), request));
    }

    @DeleteMapping("/{contentId}")
    public ResponseEntity<Void> removeFavorite(
            @AuthenticationPrincipal CobraPrincipal principal,
            @PathVariable String contentId,
            @RequestParam(required = false) UUID sourceId) {
        favoriteService.removeFavorite(principal.getUserId(), contentId, sourceId);
        return ResponseEntity.noContent().build();
    }
}
