package com.cobra.server.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "watch_history",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "content_id", "source_id"})
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WatchHistory {

    @Id
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id")
    private Device device;

    @Column(name = "content_id", length = 255, nullable = false)
    private String contentId;

    @Column(name = "content_type", length = 20)
    private String contentType; // live | movie | series

    @Column(name = "content_name", length = 255)
    private String contentName;

    @Column(name = "content_icon", length = 500)
    private String contentIcon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_id")
    private Source source;

    @Builder.Default
    @Column(name = "last_position_seconds")
    private int lastPositionSeconds = 0;

    @Column(name = "total_duration_seconds")
    private Integer totalDurationSeconds;

    @Builder.Default
    @Column(name = "watched_duration_seconds")
    private int watchedDurationSeconds = 0;

    @Column(name = "first_watched_at")
    private Instant firstWatchedAt;

    @Column(name = "last_watched_at")
    private Instant lastWatchedAt;

    @PrePersist
    protected void onCreate() {
        firstWatchedAt = Instant.now();
        lastWatchedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        lastWatchedAt = Instant.now();
    }
}
