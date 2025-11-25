package com.healthcare.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthcare.dto.CreateAppointmentRequest;
import com.healthcare.entity.User;
import com.healthcare.repository.UserRepository;
import com.healthcare.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AppointmentControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    @Autowired
    private UserRepository userRepository;
    
    private String patientToken;
    private String doctorToken;
    
    @BeforeEach
    void setUp() {
        // Generate tokens for testing
        UserDetails patientDetails = userDetailsService.loadUserByUsername("patient1@example.com");
        patientToken = jwtUtil.generateToken(patientDetails);
        
        UserDetails doctorDetails = userDetailsService.loadUserByUsername("doctor1@example.com");
        doctorToken = jwtUtil.generateToken(doctorDetails);
    }
    
    @Test
    void testGetPatientAppointments_WithValidToken() throws Exception {
        mockMvc.perform(get("/api/appointments/patient")
                .header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
    
    @Test
    void testGetPatientAppointments_WithoutToken() throws Exception {
        mockMvc.perform(get("/api/appointments/patient"))
                .andExpect(status().isForbidden());
    }
    
    @Test
    void testGetDoctorAppointments_WithValidToken() throws Exception {
        mockMvc.perform(get("/api/appointments/doctor")
                .header("Authorization", "Bearer " + doctorToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
    
    @Test
    void testCreateAppointment_WithValidData() throws Exception {
        CreateAppointmentRequest request = new CreateAppointmentRequest();
        request.setDoctorId(1L);
        request.setAppointmentDate(LocalDateTime.now().plusDays(5));
        request.setReason("Regular checkup");
        
        mockMvc.perform(post("/api/appointments")
                .header("Authorization", "Bearer " + patientToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }
}
