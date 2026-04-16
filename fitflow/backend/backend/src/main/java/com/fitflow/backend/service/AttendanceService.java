package com.fitflow.backend.service;

import com.fitflow.backend.entity.Attendance;
import com.fitflow.backend.repository.AttendanceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import com.fitflow.backend.dto.AttendanceRequest;
import com.fitflow.backend.dto.AttendanceResponse;

import com.fitflow.backend.exception.CustomException;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;

    public AttendanceService(AttendanceRepository attendanceRepository) {
        this.attendanceRepository = attendanceRepository;
    }

    // 출석 저장
    public AttendanceResponse save(AttendanceRequest request) {

        boolean exists = attendanceRepository
                .findByUserNameAndGymNameAndCheckOutTimeIsNull(
                        request.getUserName(),
                        request.getGymName()
                )
                .isPresent();

        if (exists) {
            throw new CustomException("이미 입장한 사용자입니다.");
        }

        Attendance attendance = new Attendance(
                request.getUserName(),
                request.getGymName()
        );

        Attendance saved = attendanceRepository.save(attendance);

        return new AttendanceResponse(
                saved.getId(),
                saved.getUserName(),
                saved.getGymName(),
                saved.getCheckInTime(),
                saved.getCheckOutTime()
        );
    }

    // 전체 조회
    public List<AttendanceResponse> getAll(String gymName) {

        List<Attendance> list;

        if (gymName != null) {
            list = attendanceRepository.findByGymName(gymName);
        } else {
            list = attendanceRepository.findAll();
        }

        return list.stream()
                .map(a -> new AttendanceResponse(
                        a.getId(),
                        a.getUserName(),
                        a.getGymName(),
                        a.getCheckInTime(),
                        a.getCheckOutTime()
                ))
                .toList();
    }

    // 퇴장 기능
    public void checkOut(Long id) {

        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new CustomException("출석 기록이 없습니다."));

        attendance.setCheckOutTime(LocalDateTime.now());

        attendanceRepository.save(attendance);
    }

    // 전체 혼잡도
    public int getCongestion(String gymName) {
        return attendanceRepository
                .findByGymNameAndCheckOutTimeIsNull(gymName)
                .size();
    }

    // 최근 1시간 혼잡도
    public int getRecentCongestion(String gymName) {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);

        return attendanceRepository
                .findByGymNameAndCheckInTimeAfter(gymName, oneHourAgo)
                .size();
    }
}
