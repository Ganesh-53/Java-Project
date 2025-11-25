package com.healthcare.repository;

import com.healthcare.entity.Appointment;
import com.healthcare.entity.DoctorProfile;
import com.healthcare.entity.PatientProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatient(PatientProfile patient);
    List<Appointment> findByDoctor(DoctorProfile doctor);
    
    @Query("SELECT COUNT(a) > 0 FROM Appointment a WHERE a.doctor = :doctor " +
           "AND a.status != 'CANCELLED' " +
           "AND ((a.appointmentDate <= :endTime AND a.appointmentDate >= :startTime))")
    boolean existsConflictingAppointment(
        @Param("doctor") DoctorProfile doctor,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
}
