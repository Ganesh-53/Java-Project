package com.healthcare.repository;

import com.healthcare.entity.MedicalRecord;
import com.healthcare.entity.PatientProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    List<MedicalRecord> findByPatient(PatientProfile patient);
}
