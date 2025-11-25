package com.healthcare.repository;

import com.healthcare.entity.AvailabilitySlot;
import com.healthcare.entity.DoctorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot, Long> {
    List<AvailabilitySlot> findByDoctor(DoctorProfile doctor);
    
    @Query("SELECT a FROM AvailabilitySlot a WHERE a.doctor = :doctor " +
           "AND a.isAvailable = true " +
           "AND a.startTime >= :startDate AND a.endTime <= :endDate")
    List<AvailabilitySlot> findAvailableSlotsByDoctorAndDateRange(
        @Param("doctor") DoctorProfile doctor,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
}
