package com.healthcare.controller;

import com.healthcare.dto.CreateMedicalRecordRequest;
import com.healthcare.dto.MedicalRecordDTO;
import com.healthcare.service.MedicalRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/medical-records")
@Tag(name = "Medical Records", description = "Medical record management endpoints")
public class MedicalRecordController {
    
    @Autowired
    private MedicalRecordService medicalRecordService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    @Operation(summary = "Create medical record (Doctor/Admin only)")
    public ResponseEntity<MedicalRecordDTO> createMedicalRecord(
            @Valid @RequestBody CreateMedicalRecordRequest request) {
        return ResponseEntity.ok(medicalRecordService.createMedicalRecord(request));
    }
}
