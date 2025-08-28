package com.cafemanagement.cafemanagementbackend.table.controller;

import com.cafemanagement.cafemanagementbackend.table.dto.ban.BanRequest;
import com.cafemanagement.cafemanagementbackend.table.dto.ban.BanResponse;
import com.cafemanagement.cafemanagementbackend.table.service.BanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ban")
@Tag(name = "Quản lý Bàn", description = "API quản lý thông tin các bàn trong quán cà phê")
public class BanController {
    private final BanService banService;

    public BanController(BanService banService) {
        this.banService = banService;
    }

    @Operation(summary = "Tạo một bàn mới")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tạo bàn thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @PostMapping
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<BanResponse> createBan(@Valid @RequestBody BanRequest banRequest) {
        BanResponse banResponse = banService.createBan(banRequest);
        return new ResponseEntity<>(banResponse, HttpStatus.CREATED);
    }

    @Operation(summary = "Lấy danh sách tất cả các bàn")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách bàn thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE', 'THU_NGAN', 'PHUC_VU')")
    public ResponseEntity<List<BanResponse>> getAllBan() {
        List<BanResponse> banResponses = banService.getAllBan();
        return ResponseEntity.ok(banResponses);
    }

    @Operation(summary = "Lấy thông tin bàn theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tìm thấy bàn"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy bàn"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE', 'THU_NGAN', 'PHUC_VU')")
    public ResponseEntity<BanResponse> getBanById(@PathVariable Long id) {
        BanResponse banResponse = banService.getBanById(id);
        return ResponseEntity.ok(banResponse);
    }

    @Operation(summary = "Cập nhật thông tin bàn theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật bàn thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy bàn"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<BanResponse> updateBan(@PathVariable Long id, @Valid @RequestBody BanRequest banRequest) {
        BanResponse banResponse = banService.updateBan(id, banRequest);
        return ResponseEntity.ok(banResponse);
    }

    @Operation(summary = "Cập nhật trạng thái bàn theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật trạng thái bàn thành công"),
            @ApiResponse(responseCode = "400", description = "Trạng thái không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy bàn"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @PatchMapping("/{id}/trang-thai") // Sử dụng PATCH cho cập nhật một phần
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE', 'THU_NGAN', 'PHUC_VU')")
    // Nhân viên cũng có thể thay đổi trạng thái
    public ResponseEntity<BanResponse> updateTrangThaiBan(@PathVariable Long id, @RequestParam String trangThai) {
        BanResponse banResponse = banService.updateTrangThaiBan(id, trangThai);
        return ResponseEntity.ok(banResponse);
    }

    @Operation(summary = "Xóa bàn theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa bàn thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy bàn"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<Void> deleteBan(@PathVariable Long id) {
        banService.deleteBan(id);
        return ResponseEntity.noContent().build();
    }
}