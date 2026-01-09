package org.smartsprout.smartsprout_backend_v2.repository;

import org.smartsprout.smartsprout_backend_v2.entity.WateringPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WateringPlanRepository extends JpaRepository<WateringPlan, UUID> {
    List<WateringPlan> findByDeviceUserId(UUID deviceUserId);
    
    @Query("SELECT wp FROM WateringPlan wp WHERE wp.isActive = true AND wp.time <= :currentTime")
    List<WateringPlan> findActivePlansByTime(java.time.LocalTime currentTime);
}

