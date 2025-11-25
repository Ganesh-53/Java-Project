package com.healthcare.service;

import com.healthcare.dto.AvailabilitySlotDTO;
import com.healthcare.dto.CreateAvailabilitySlotRequest;
import com.healthcare.entity.AvailabilitySlot;
import com.healthcare.entity.DoctorProfile;
import com.healthcare.entity.User;
import com.healthcare.repository.AvailabilitySlotRepository;
import com.healthcare.repository.DoctorProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DoctorService {
    
    private static final Logger logger = LoggerFactory.getLogger(DoctorService.class);
    
    @Autowired
    private DoctorProfileRepository doctorProfileRepository;
    
    @Autowired
    private AvailabilitySlotRepository availabilitySlotRepository;
    
    @Autowired
    private UserService userService;
    
    @Transactional
    public AvailabilitySlotDTO createAvailabilitySlot(CreateAvailabilitySlotRequest request) {
        User currentUser = userService.getCurrentUser();
        DoctorProfile doctor = doctorProfileRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Doctor profile not found"));
        
        AvailabilitySlot slot = new AvailabilitySlot();
        slot.setDoctor(doctor);
        slot.setStartTime(request.getStartTime());
        slot.setEndTime(request.getEndTime());
        slot.setIsAvailable(request.getIsAvailable());
        
        slot = availabilitySlotRepository.save(slot);
        logger.info("Availability slot created for doctor {}", doctor.getId());
        
        return convertToDTO(slot);
    }
    
    public List<AvailabilitySlotDTO> getDoctorAvailabilitySlots() {
        User currentUser = userService.getCurrentUser();
        DoctorProfile doctor = doctorProfileRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Doctor profile not found"));
        
        return availabilitySlotRepository.findByDoctor(doctor).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<AvailabilitySlotDTO> getAvailableSlotsByDoctorAndDate(Long doctorId, LocalDate date) {
        DoctorProfile doctor = doctorProfileRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        
        return availabilitySlotRepository.findAvailableSlotsByDoctorAndDateRange(doctor, startOfDay, endOfDay)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public void deleteAvailabilitySlot(Long slotId) {
        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Availability slot not found"));
        
        availabilitySlotRepository.delete(slot);
        logger.info("Availability slot {} deleted", slotId);
    }
    
    public List<DoctorProfile> getAllDoctors() {
        return doctorProfileRepository.findAll();
    }
    
    private AvailabilitySlotDTO convertToDTO(AvailabilitySlot slot) {
        AvailabilitySlotDTO dto = new AvailabilitySlotDTO();
        dto.setId(slot.getId());
        dto.setDoctorId(slot.getDoctor().getId());
        dto.setDoctorName(slot.getDoctor().getUser().getFirstName() + " " + 
                         slot.getDoctor().getUser().getLastName());
        dto.setStartTime(slot.getStartTime());
        dto.setEndTime(slot.getEndTime());
        dto.setIsAvailable(slot.getIsAvailable());
        return dto;
    }
}
