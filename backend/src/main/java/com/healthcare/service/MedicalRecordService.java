package com.healthcare.service;

import com.healthcare.dto.CreateMedicalRecordRequest;
import com.healthcare.dto.MedicalRecordDTO;
import com.healthcare.entity.Appointment;
import com.healthcare.entity.DoctorProfile;
import com.healthcare.entity.MedicalRecord;
import com.healthcare.entity.PatientProfile;
import com.healthcare.entity.User;
import com.healthcare.repository.AppointmentRepository;
import com.healthcare.repository.DoctorProfileRepository;
import com.healthcare.repository.MedicalRecordRepository;
import com.healthcare.repository.PatientProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MedicalRecordService {
    
    private static final Logger logger = LoggerFactory.getLogger(MedicalRecordService.class);
    
    @Autowired
    private MedicalRecordRepository medicalRecordRepository;
    
    @Autowired
    private PatientProfileRepository patientProfileRepository;
    
    @Autowired
    private DoctorProfileRepository doctorProfileRepository;
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private UserService userService;
    
    @Transactional
    public MedicalRecordDTO createMedicalRecord(CreateMedicalRecordRequest request) {
        User currentUser = userService.getCurrentUser();
        
        // Only doctors and admins can create medical records
        if (currentUser.getRole() != User.Role.DOCTOR && currentUser.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("Only doctors and admins can create medical records");
        }
        
        PatientProfile patient = patientProfileRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        
        DoctorProfile doctor;
        if (currentUser.getRole() == User.Role.DOCTOR) {
            doctor = doctorProfileRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new RuntimeException("Doctor profile not found"));
        } else {
            // Admin creating record - need to specify doctor
            throw new RuntimeException("Admin must specify doctor for medical record");
        }
        
        MedicalRecord record = new MedicalRecord();
        record.setPatient(patient);
        record.setDoctor(doctor);
        record.setDiagnosis(request.getDiagnosis());
        record.setPrescription(request.getPrescription());
        record.setNotes(request.getNotes());
        
        if (request.getAppointmentId() != null) {
            Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                    .orElseThrow(() -> new RuntimeException("Appointment not found"));
            record.setAppointment(appointment);
        }
        
        record = medicalRecordRepository.save(record);
        logger.info("Medical record created: ID {}", record.getId());
        
        return convertToDTO(record);
    }
    
    public List<MedicalRecordDTO> getPatientMedicalRecords() {
        User currentUser = userService.getCurrentUser();
        PatientProfile patient = patientProfileRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Patient profile not found"));
        
        return medicalRecordRepository.findByPatient(patient).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<MedicalRecordDTO> getMedicalRecordsByPatientId(Long patientId) {
        User currentUser = userService.getCurrentUser();
        
        // Only doctors and admins can view other patients' records
        if (currentUser.getRole() != User.Role.DOCTOR && currentUser.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("Unauthorized access to medical records");
        }
        
        PatientProfile patient = patientProfileRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        
        return medicalRecordRepository.findByPatient(patient).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    private MedicalRecordDTO convertToDTO(MedicalRecord record) {
        MedicalRecordDTO dto = new MedicalRecordDTO();
        dto.setId(record.getId());
        dto.setPatientId(record.getPatient().getId());
        dto.setPatientName(record.getPatient().getUser().getFirstName() + " " + 
                          record.getPatient().getUser().getLastName());
        dto.setDoctorId(record.getDoctor().getId());
        dto.setDoctorName(record.getDoctor().getUser().getFirstName() + " " + 
                         record.getDoctor().getUser().getLastName());
        if (record.getAppointment() != null) {
            dto.setAppointmentId(record.getAppointment().getId());
        }
        dto.setDiagnosis(record.getDiagnosis());
        dto.setPrescription(record.getPrescription());
        dto.setNotes(record.getNotes());
        dto.setCreatedAt(record.getCreatedAt());
        return dto;
    }
}
