package com.cobra.server.repository;

import com.cobra.server.entity.Source;
import com.cobra.server.entity.User;
import com.cobra.server.entity.WatchHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface WatchHistoryRepository extends JpaRepository<WatchHistory, UUID> {

    Page<WatchHistory> findByUser(User user, Pageable pageable);

    Optional<WatchHistory> findByUserAndContentIdAndSource(User user, String contentId, Source source);

    void deleteByUserAndContentIdAndSource(User user, String contentId, Source source);

    void deleteByUser(User user);
}
