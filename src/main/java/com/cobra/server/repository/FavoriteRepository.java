package com.cobra.server.repository;

import com.cobra.server.entity.Favorite;
import com.cobra.server.entity.Source;
import com.cobra.server.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, UUID> {

    Page<Favorite> findByUser(User user, Pageable pageable);

    Optional<Favorite> findByUserAndContentIdAndSource(User user, String contentId, Source source);

    boolean existsByUserAndContentIdAndSource(User user, String contentId, Source source);

    void deleteByUserAndContentIdAndSource(User user, String contentId, Source source);
}
