package com.cobra.server.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sources")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Source {

    @Id
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "type", length = 10, nullable = false)
    private String type; // 'm3u' or 'xtream'

    @Column(name = "name", length = 100)
    private String name;

    @Column(name = "url", length = 500, nullable = false)
    private String url;

    @Column(name = "username", length = 100)
    private String username;

    // Stored AES-encrypted
    @Column(name = "password", length = 255)
    private String password;

    @Builder.Default
    @Column(name = "scope", length = 10, nullable = false)
    private String scope = "user"; // 'admin' or 'user'

    @Builder.Default
    @Column(name = "is_global", nullable = false)
    private boolean global = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
