package com.cafemanagement.cafemanagementbackend.employee.controller;

import com.cafemanagement.cafemanagementbackend.employee.dto.cham_cong.ChamCongResponse;
import com.cafemanagement.cafemanagementbackend.employee.dto.cham_cong.CheckInRequest;
import com.cafemanagement.cafemanagementbackend.employee.service.ChamCongService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cham-cong")
@Tag(name = "Quản lý chấm công", description = "API quản lý thông tin chấm công của nhân viên")
public class ChamCongController {
    private final ChamCongService chamCongService;

    public ChamCongController(ChamCongService chamCongService) {
        this.chamCongService = chamCongService;
    }

    @Operation(summary = "Thực hiện chấm công vào (Check-in)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Chấm công vào thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Lỗi nghiệp vụ (ví dụ: đã chấm công vào, không có lịch làm việc)"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy nhân viên/lịch làm việc")
    })
    @PostMapping("/check-in")
    public ResponseEntity<ChamCongResponse> checkIn(@Valid @RequestBody CheckInRequest request) {
        ChamCongResponse response = chamCongService.checkIn(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(summary = "Thực hiện chấm công ra (Check-out)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Chấm công ra thành công"),
            @ApiResponse(responseCode = "400", description = "Lỗi nghiệp vụ (ví dụ: chưa chấm công vào)"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy nhân viên/bản ghi chấm công")
    })
    @PostMapping("/check-out/{nhanVienId}") // Hoặc /check-out, nhận Id từ Auth Context
    public ResponseEntity<ChamCongResponse> checkOut(@PathVariable Long nhanVienId) {
        ChamCongResponse response = chamCongService.checkOut(nhanVienId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Lấy tất cả các bản ghi chấm công (dành cho quản lý)")
    @GetMapping
    public ResponseEntity<List<ChamCongResponse>> getAllChamCong() {
        List<ChamCongResponse> responses = chamCongService.getAllChamCong();
        return ResponseEntity.ok(responses);
    }

    @Operation(summary = "Lấy bản ghi chấm công theo ID (dành cho quản lý)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tìm thấy bản ghi chấm công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi chấm công")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ChamCongResponse> getChamCongById(@PathVariable Long id) {
        ChamCongResponse response = chamCongService.getChamCongById(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Lấy trạng thái chấm công gần nhất trong ngày của nhân viên")
    @GetMapping("/latest-today/{nhanVienId}")
    public ResponseEntity<ChamCongResponse> getLatestTodayAttendance(@PathVariable Long nhanVienId) {
        return chamCongService.getLatestTodayAttendance(nhanVienId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.ok(null)); // Trả về 200 OK với body null nếu không có
    }

    // Bạn có thể thêm các API cho Quản lý để chỉnh sửa hoặc xóa bản ghi chấm công nếu cần
}