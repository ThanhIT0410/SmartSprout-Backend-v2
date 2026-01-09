package org.smartsprout.smartsprout_backend_v2.repository;

import jakarta.persistence.LockModeType;
import org.smartsprout.smartsprout_backend_v2.entity.PumpCommandHistory;
import org.smartsprout.smartsprout_backend_v2.enums.PumpCommandStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PumpCommandHistoryRepository extends JpaRepository<PumpCommandHistory, UUID> {
    List<PumpCommandHistory> findByDeviceId(String deviceId);
    List<PumpCommandHistory> findByDeviceIdOrderByCreatedAtDesc(String deviceId);
    Optional<PumpCommandHistory> findByCommandId(UUID commandId);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PumpCommandHistory> findFirstByDeviceIdOrderByCreatedAtDesc(String deviceId);
    
    List<PumpCommandHistory> findByDeviceIdAndStatusInOrderByCreatedAtDesc(String deviceId, List<PumpCommandStatus> statuses);
}

