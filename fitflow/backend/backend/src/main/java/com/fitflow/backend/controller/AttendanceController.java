package com.fitflow.backend.controller;

import com.fitflow.backend.entity.Attendance;
import com.fitflow.backend.service.AttendanceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.fitflow.backend.dto.AttendanceRequest;
import com.fitflow.backend.dto.AttendanceResponse;
import com.fitflow.backend.dto.ApiResponse;

import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    // 출석 저장
    @PostMapping
    public ApiResponse<AttendanceResponse> create(@RequestBody AttendanceRequest request) {

        AttendanceResponse result = attendanceService.save(request);

        return new ApiResponse<>(200, "출석 성공", result);
    }

    // 조회
    @GetMapping
    public ApiResponse<List<AttendanceResponse>> getAttendance(
            @RequestParam(required = false) String gymName) {

        return new ApiResponse<>(200, "조회 성공",
                attendanceService.getAll(gymName));
    }

    // 퇴장
    @PatchMapping("/checkout/{id}")
    public void checkOut(@PathVariable Long id) {
        attendanceService.checkOut(id);
    }

    // 혼잡도
    @GetMapping("/congestion")
    public ApiResponse<Integer> getCongestion(@RequestParam String gymName) {
        return new ApiResponse<>(200, "혼잡도 조회 성공",
                attendanceService.getCongestion(gymName));
    }

    // 최근 혼잡도
    @GetMapping("/congestion/recent")
    public int getRecentCongestion(@RequestParam String gymName) {
        return attendanceService.getRecentCongestion(gymName);
    }

}