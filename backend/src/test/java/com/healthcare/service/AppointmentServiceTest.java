package com.healthcare.service;

import com.healthcare.dto.AppointmentDTO;
import com.healthcare.dto.CreateAppointmentRequest;
import com.healthcare.entity.*;
import com.healthcare.repository.AppointmentRepository;
import com.healthcare.repository.DoctorProfileRepository;
import com.healthcare.repository.PatientProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {
    
    @Mock
    private AppointmentRepository appointmentRepository;
    
    @Mock
    private DoctorProfileRepository doctorProfileRepository;
    
    @Mock
    private PatientProfileRepository patientProfileRepository;
    
    @Mock
    private UserService userService;
    
    @InjectMocks
    private AppointmentService appointmentService;
    
    private User patientUser;
    private User doctorUser;
    private PatientProfile patientProfile;
    private DoctorProfile doctorProfile;
    private CreateAppointmentRequest request;
    
    @BeforeEach
    void setUp() {
        patientUser = new User();
        patientUser.setId(1L);
        patientUser.setEmail("patient@example.com");
        patientUser.setFirstName("John");
        patientUser.setLastName("Doe");
        patientUser.setRole(User.Role.PATIENT);
        
        doctorUser = new User();
        doctorUser.setId(2L);
        doctorUser.setEmail("doctor@example.com");
        doctorUser.setFirstName("Dr");
        doctorUser.setLastName("Smith");
        doctorUser.setRole(User.Role.DOCTOR);
        
        patientProfile = new PatientProfile();
        patientProfile.setId(1L);
        patientProfile.setUser(patientUser);
        
        doctorProfile = new DoctorProfile();
        doctorProfile.setId(1L);
        doctorProfile.setUser(doctorUser);
        doctorProfile.setSpecialization("Cardiology");
        
        request = new CreateAppointmentRequest();
        request.setDoctorId(1L);
        request.setAppointmentDate(LocalDateTime.now().plusDays(1));
        request.setReason("Checkup");
    }
    
    @Test
    void testCreateAppointment_Success() {
        when(userService.getCurrentUser()).thenReturn(patientUser);
        when(patientProfileRepository.findByUserId(1L)).thenReturn(Optional.of(patientProfile));
        when(doctorProfileRepository.findById(1L)).thenReturn(Optional.of(doctorProfile));
        when(appointmentRepository.existsConflictingAppointment(any(), any(), any())).thenReturn(false);
        
        Appointment savedAppointment = new Appointment();
        savedAppointment.setId(1L);
        savedAppointment.setPatient(patientProfile);
        savedAppointment.setDoctor(doctorProfile);
        savedAppointment.setAppointmentDate(request.getAppointmentDate());
        savedAppointment.setReason(request.getReason());
        savedAppointment.setStatus(Appointment.AppointmentStatus.PENDING);
        
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(savedAppointment);
        
        AppointmentDTO result = appointmentService.createAppointment(request);
        
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(Appointment.AppointmentStatus.PENDING, result.getStatus());
        
        verify(appointmentRepository).save(any(Appointment.class));
    }
    
    @Test
    void testCreateAppointment_ConflictDetected() {
        when(userService.getCurrentUser()).thenReturn(patientUser);
        when(patientProfileRepository.findByUserId(1L)).thenReturn(Optional.of(patientProfile));
        when(doctorProfileRepository.findById(1L)).thenReturn(Optional.of(doctorProfile));
        when(appointmentRepository.existsConflictingAppointment(any(), any(), any())).thenReturn(true);
        
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            appointmentService.createAppointment(request);
        });
        
        assertEquals("Doctor already has an appointment at this time", exception.getMessage());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }
    
    @Test
    void testRescheduleAppointment_Success() {
        Appointment appointment = new Appointment();
        appointment.setId(1L);
        appointment.setPatient(patientProfile);
        appointment.setDoctor(doctorProfile);
        appointment.setAppointmentDate(LocalDateTime.now().plusDays(1));
        
        LocalDateTime newDate = LocalDateTime.now().plusDays(2);
        
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.existsConflictingAppointment(any(), any(), any())).thenReturn(false);
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);
        
        AppointmentDTO result = appointmentService.rescheduleAppointment(1L, newDate);
        
        assertNotNull(result);
        verify(appointmentRepository).save(any(Appointment.class));
    }
}
