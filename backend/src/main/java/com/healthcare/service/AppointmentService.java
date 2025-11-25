package com.healthcare.service;

import com.healthcare.dto.AppointmentDTO;
import com.healthcare.dto.CreateAppointmentRequest;
import com.healthcare.entity.Appointment;
import com.healthcare.entity.DoctorProfile;
import com.healthcare.entity.PatientProfile;
import com.healthcare.entity.User;
import com.healthcare.repository.AppointmentRepository;
import com.healthcare.repository.DoctorProfileRepository;
import com.healthcare.repository.PatientProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppointmentService {
    
    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private DoctorProfileRepository doctorProfileRepository;
    
    @Autowired
    private PatientProfileRepository patientProfileRepository;
    
    @Autowired
    private UserService userService;
    
    @Transactional
    public AppointmentDTO createAppointment(CreateAppointmentRequest request) {
        User currentUser = userService.getCurrentUser();
        
        PatientProfile patient = patientProfileRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Patient profile not found"));
        
        DoctorProfile doctor = doctorProfileRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        
        // Check for appointment conflicts
        LocalDateTime endTime = request.getAppointmentDate().plusHours(1);
        boolean hasConflict = appointmentRepository.existsConflictingAppointment(
                doctor, request.getAppointmentDate(), endTime);
        
        if (hasConflict) {
            throw new RuntimeException("Doctor already has an appointment at this time");
        }
        
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setReason(request.getReason());
        appointment.setStatus(Appointment.AppointmentStatus.PENDING);
        
        appointment = appointmentRepository.save(appointment);
        logger.info("Appointment created: ID {}", appointment.getId());
        
        return convertToDTO(appointment);
    }
    
    public List<AppointmentDTO> getPatientAppointments() {
        User currentUser = userService.getCurrentUser();
        PatientProfile patient = patientProfileRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Patient profile not found"));
        
        return appointmentRepository.findByPatient(patient).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<AppointmentDTO> getDoctorAppointments() {
        User currentUser = userService.getCurrentUser();
        DoctorProfile doctor = doctorProfileRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Doctor profile not found"));
        
        return appointmentRepository.findByDoctor(doctor).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<AppointmentDTO> getAllAppointments() {
        return appointmentRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public AppointmentDTO updateAppointmentStatus(Long id, Appointment.AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        
        appointment.setStatus(status);
        appointment = appointmentRepository.save(appointment);
        logger.info("Appointment {} status updated to {}", id, status);
        
        return convertToDTO(appointment);
    }
    
    @Transactional
    public AppointmentDTO rescheduleAppointment(Long id, LocalDateTime newDate) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        
        // Check for conflicts at new time
        LocalDateTime endTime = newDate.plusHours(1);
        boolean hasConflict = appointmentRepository.existsConflictingAppointment(
                appointment.getDoctor(), newDate, endTime);
        
        if (hasConflict) {
            throw new RuntimeException("Doctor already has an appointment at this time");
        }
        
        appointment.setAppointmentDate(newDate);
        appointment = appointmentRepository.save(appointment);
        logger.info("Appointment {} rescheduled to {}", id, newDate);
        
        return convertToDTO(appointment);
    }
    
    private AppointmentDTO convertToDTO(Appointment appointment) {
        AppointmentDTO dto = new AppointmentDTO();
        dto.setId(appointment.getId());
        dto.setPatientId(appointment.getPatient().getId());
        dto.setPatientName(appointment.getPatient().getUser().getFirstName() + " " + 
                          appointment.getPatient().getUser().getLastName());
        dto.setDoctorId(appointment.getDoctor().getId());
        dto.setDoctorName(appointment.getDoctor().getUser().getFirstName() + " " + 
                         appointment.getDoctor().getUser().getLastName());
        dto.setDoctorSpecialization(appointment.getDoctor().getSpecialization());
        dto.setAppointmentDate(appointment.getAppointmentDate());
        dto.setStatus(appointment.getStatus());
        dto.setReason(appointment.getReason());
        dto.setNotes(appointment.getNotes());
        dto.setCreatedAt(appointment.getCreatedAt());
        return dto;
    }
}
