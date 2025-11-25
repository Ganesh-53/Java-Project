package com.healthcare.controller;

import com.healthcare.dto.AvailabilitySlotDTO;
import com.healthcare.dto.CreateAvailabilitySlotRequest;
import com.healthcare.entity.DoctorProfile;
import com.healthcare.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@Tag(name = "Doctors", description = "Doctor management endpoints")
public class DoctorController {
    
    @Autowired
    private DoctorService doctorService;
    
    @PostMapping("/availability")
    @Operation(summary = "Create availability slot (Doctor only)")
    public ResponseEntity<AvailabilitySlotDTO> createAvailabilitySlot(
            @Valid @RequestBody CreateAvailabilitySlotRequest request) {
        return ResponseEntity.ok(doctorService.createAvailabilitySlot(request));
    }
    
    @GetMapping("/availability")
    @Operation(summary = "Get doctor's availability slots")
    public ResponseEntity<List<AvailabilitySlotDTO>> getDoctorAvailabilitySlots() {
        return ResponseEntity.ok(doctorService.getDoctorAvailabilitySlots());
    }
    
    @GetMapping("/{doctorId}/available-slots")
    @Operation(summary = "Get available slots for a doctor on a specific date")
    public ResponseEntity<List<AvailabilitySlotDTO>> getAvailableSlots(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(doctorService.getAvailableSlotsByDoctorAndDate(doctorId, date));
    }
    
    @DeleteMapping("/availability/{slotId}")
    @Operation(summary = "Delete availability slot")
    public ResponseEntity<Void> deleteAvailabilitySlot(@PathVariable Long slotId) {
        doctorService.deleteAvailabilitySlot(slotId);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping
    @Operation(summary = "Get all doctors")
    public ResponseEntity<List<DoctorProfile>> getAllDoctors() {
        return ResponseEntity.ok(doctorService.getAllDoctors());
    }
}
