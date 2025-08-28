package com.cafemanagement.cafemanagementbackend.menu.controller;

import com.cafemanagement.cafemanagementbackend.menu.dto.danh_muc.DanhMucRequest;
import com.cafemanagement.cafemanagementbackend.menu.dto.danh_muc.DanhMucResponse;
import com.cafemanagement.cafemanagementbackend.menu.service.DanhMucService;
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
@RequestMapping("/api/v1/danh-muc")
@Tag(name = "Quản lý Danh mục", description = "API quản lý các danh mục món ăn/đồ uống")
public class DanhMucController {
    private final DanhMucService danhMucService;

    public DanhMucController(DanhMucService danhMucService) {
        this.danhMucService = danhMucService;
    }

    @Operation(summary = "Tạo một danh mục mới")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tạo danh mục thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Tên danh mục đã tồn tại"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @PostMapping
    @PreAuthorize("hasRole('QUAN_LY')") // Chỉ quản lý mới được tạo danh mục
    public ResponseEntity<DanhMucResponse> createDanhMuc(@Valid @RequestBody DanhMucRequest request) {
        DanhMucResponse response = danhMucService.createDanhMuc(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(summary = "Lấy danh sách tất cả các danh mục")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách danh mục thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE', 'THU_NGAN', 'PHUC_VU')") // Tất cả nhân viên có thể xem
    public ResponseEntity<List<DanhMucResponse>> getAllDanhMuc() {
        List<DanhMucResponse> responses = danhMucService.getAllDanhMuc();
        return ResponseEntity.ok(responses);
    }

    @Operation(summary = "Lấy thông tin danh mục theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tìm thấy danh mục"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy danh mục"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE', 'THU_NGAN', 'PHUC_VU')")
    public ResponseEntity<DanhMucResponse> getDanhMucById(@PathVariable Long id) {
        DanhMucResponse response = danhMucService.getDanhMucById(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Cập nhật thông tin danh mục theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật danh mục thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Tên danh mục đã tồn tại"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy danh mục"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('QUAN_LY')") // Chỉ quản lý mới được cập nhật danh mục
    public ResponseEntity<DanhMucResponse> updateDanhMuc(@PathVariable Long id, @Valid @RequestBody DanhMucRequest request) {
        DanhMucResponse response = danhMucService.updateDanhMuc(id, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Xóa danh mục theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa danh mục thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy danh mục"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
            @ApiResponse(responseCode = "409", description = "Không thể xóa danh mục đang có món ăn/đồ uống liên kết")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('QUAN_LY')") // Chỉ quản lý mới được xóa danh mục
    public ResponseEntity<Void> deleteDanhMuc(@PathVariable Long id) {
        danhMucService.deleteDanhMuc(id);
        return ResponseEntity.noContent().build();
    }
}