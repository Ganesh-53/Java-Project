package com.healthcare.controller;

import com.healthcare.dto.MedicalRecordDTO;
import com.healthcare.service.MedicalRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
@Tag(name = "Patients", description = "Patient management endpoints")
public class PatientController {
    
    @Autowired
    private MedicalRecordService medicalRecordService;
    
    @GetMapping("/medical-records")
    @Operation(summary = "Get patient's medical records")
    public ResponseEntity<List<MedicalRecordDTO>> getPatientMedicalRecords() {
        return ResponseEntity.ok(medicalRecordService.getPatientMedicalRecords());
    }
    
    @GetMapping("/{patientId}/medical-records")
    @Operation(summary = "Get medical records by patient ID (Doctor/Admin only)")
    public ResponseEntity<List<MedicalRecordDTO>> getMedicalRecordsByPatientId(@PathVariable Long patientId) {
        return ResponseEntity.ok(medicalRecordService.getMedicalRecordsByPatientId(patientId));
    }
}
