package com.cobra.server.service;

import com.cobra.server.dto.request.FavoriteRequest;
import com.cobra.server.dto.response.FavoriteResponse;
import com.cobra.server.entity.Favorite;
import com.cobra.server.entity.Source;
import com.cobra.server.entity.User;
import com.cobra.server.exception.DuplicateEntryException;
import com.cobra.server.exception.ResourceNotFoundException;
import com.cobra.server.repository.FavoriteRepository;
import com.cobra.server.repository.SourceRepository;
import com.cobra.server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final SourceRepository sourceRepository;

    public Page<FavoriteResponse> getFavorites(UUID userId, Pageable pageable) {
        User user = findUser(userId);
        return favoriteRepository.findByUser(user, pageable).map(this::toResponse);
    }

    @Transactional
    public FavoriteResponse addFavorite(UUID userId, FavoriteRequest request) {
        User user = findUser(userId);
        Source source = request.getSourceId() != null
                ? sourceRepository.findById(request.getSourceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Source", request.getSourceId()))
                : null;

        if (favoriteRepository.existsByUserAndContentIdAndSource(user, request.getContentId(), source)) {
            throw new DuplicateEntryException("Already in favorites");
        }

        Favorite favorite = Favorite.builder()
                .user(user)
                .contentId(request.getContentId())
                .contentType(request.getContentType())
                .contentName(request.getContentName())
                .contentIcon(request.getContentIcon())
                .source(source)
                .build();

        return toResponse(favoriteRepository.save(favorite));
    }

    @Transactional
    public void removeFavorite(UUID userId, String contentId, UUID sourceId) {
        User user = findUser(userId);
        Source source = sourceId != null
                ? sourceRepository.findById(sourceId)
                    .orElseThrow(() -> new ResourceNotFoundException("Source", sourceId))
                : null;

        favoriteRepository.deleteByUserAndContentIdAndSource(user, contentId, source);
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private FavoriteResponse toResponse(Favorite favorite) {
        return FavoriteResponse.builder()
                .id(favorite.getId())
                .userId(favorite.getUser().getId())
                .contentId(favorite.getContentId())
                .contentType(favorite.getContentType())
                .contentName(favorite.getContentName())
                .contentIcon(favorite.getContentIcon())
                .sourceId(favorite.getSource() != null ? favorite.getSource().getId() : null)
                .createdAt(favorite.getCreatedAt())
                .build();
    }
}
