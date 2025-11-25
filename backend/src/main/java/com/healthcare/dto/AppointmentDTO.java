package com.healthcare.dto;

import com.healthcare.entity.Appointment;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AppointmentDTO {
    private Long id;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private String doctorSpecialization;
    private LocalDateTime appointmentDate;
    private Appointment.AppointmentStatus status;
    private String reason;
    private String notes;
    private LocalDateTime createdAt;
}
