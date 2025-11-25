package com.healthcare.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AvailabilitySlotDTO {
    private Long id;
    private Long doctorId;
    private String doctorName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean isAvailable;
}
