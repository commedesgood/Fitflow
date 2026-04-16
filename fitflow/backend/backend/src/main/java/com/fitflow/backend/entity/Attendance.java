package com.fitflow.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userName;
    private String gymName;

    private LocalDateTime checkInTime = LocalDateTime.now();
    private LocalDateTime checkOutTime;

    public Attendance(String userName, String gymName) {
        this.userName = userName;
        this.gymName = gymName;
        this.checkInTime = LocalDateTime.now();
        this.checkOutTime = null;
    }
}