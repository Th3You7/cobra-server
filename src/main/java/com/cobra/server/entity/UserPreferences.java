package com.cobra.server.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_preferences")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPreferences {

    @Id
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    @Builder.Default
    @Column(name = "auto_play", nullable = false)
    private boolean autoPlay = true;

    @Builder.Default
    @Column(name = "preferred_quality", length = 20)
    private String preferredQuality = "auto";

    @Builder.Default
    @Column(name = "buffer_duration_seconds")
    private int bufferDurationSeconds = 30;

    @Builder.Default
    @Column(name = "theme", length = 20)
    private String theme = "retro";

    @Builder.Default
    @Column(name = "language", length = 10)
    private String language = "en";

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
