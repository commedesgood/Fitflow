package com.fitflow.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class AttendanceResponse {
    private Long id;
    private String userName;
    private String gymName;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
}