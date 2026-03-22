package com.cobra.server.repository;

import com.cobra.server.entity.Device;
import com.cobra.server.entity.DeviceSource;
import com.cobra.server.entity.Source;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeviceSourceRepository extends JpaRepository<DeviceSource, UUID> {

    List<DeviceSource> findByDevice(Device device);

    List<DeviceSource> findBySource(Source source);

    Optional<DeviceSource> findByDeviceAndSource(Device device, Source source);

    boolean existsByDeviceAndSource(Device device, Source source);

    void deleteByDeviceAndSource(Device device, Source source);
}
