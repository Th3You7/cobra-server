package com.cobra.server.repository;

import com.cobra.server.entity.Device;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeviceRepository extends JpaRepository<Device, UUID> {

    Optional<Device> findByDeviceKey(String deviceKey);

    @Query("""
        SELECT d FROM Device d
        WHERE (:status = 'all'
            OR (:status = 'authorized' AND d.authorized = true AND (d.expiresAt IS NULL OR d.expiresAt > :now))
            OR (:status = 'expired' AND d.authorized = true AND d.expiresAt IS NOT NULL AND d.expiresAt <= :now)
            OR (:status = 'trial' AND d.trial = true AND d.authorized = true AND (d.expiresAt IS NULL OR d.expiresAt > :now))
            OR (:status = 'pending' AND d.authorized = false))
        """)
    Page<Device> findAllByStatus(@Param("status") String status, @Param("now") Instant now, Pageable pageable);
}
