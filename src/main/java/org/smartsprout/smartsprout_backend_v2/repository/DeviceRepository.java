package org.smartsprout.smartsprout_backend_v2.repository;

import org.smartsprout.smartsprout_backend_v2.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeviceRepository extends JpaRepository<Device, UUID> {
    List<Device> findByUserId(UUID userId);
    Optional<Device> findByDeviceId(String deviceId);
    Optional<Device> findByDeviceUserIdAndUserId(UUID deviceUserId, UUID userId);
    Optional<Device> findByDeviceIdAndUserId(String deviceId, UUID userId);
}

