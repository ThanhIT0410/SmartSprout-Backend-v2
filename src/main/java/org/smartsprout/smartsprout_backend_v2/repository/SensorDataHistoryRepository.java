package org.smartsprout.smartsprout_backend_v2.repository;

import org.smartsprout.smartsprout_backend_v2.entity.SensorDataHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface SensorDataHistoryRepository extends JpaRepository<SensorDataHistory, UUID> {
    List<SensorDataHistory> findByDeviceId(String deviceId);
    List<SensorDataHistory> findByDeviceIdOrderByTimestampDesc(String deviceId);
    
    @Query("SELECT s FROM SensorDataHistory s WHERE s.deviceId = :deviceId AND s.createdAt >= :startDate ORDER BY s.createdAt DESC")
    List<SensorDataHistory> findByDeviceIdAndCreatedAtAfter(@Param("deviceId") String deviceId, @Param("startDate") LocalDateTime startDate);
}

