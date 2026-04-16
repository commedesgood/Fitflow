package com.fitflow.backend.repository;

import com.fitflow.backend.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByGymName(String gymName);

    List<Attendance> findByGymNameAndCheckInTimeAfter(
            String gymName,
            LocalDateTime time
    );

    List<Attendance> findByGymNameAndCheckOutTimeIsNull(String gymName);

    Optional<Attendance> findByUserNameAndGymNameAndCheckOutTimeIsNull(
            String userName,
            String gymName
    );
}

