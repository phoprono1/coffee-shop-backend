package com.cafemanagement.cafemanagementbackend.inventory.controller;

import com.cafemanagement.cafemanagementbackend.inventory.dto.nha_cung_cap.NhaCungCapRequest;
import com.cafemanagement.cafemanagementbackend.inventory.dto.nha_cung_cap.NhaCungCapResponse;
import com.cafemanagement.cafemanagementbackend.inventory.service.NhaCungCapService;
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
@RequestMapping("/api/v1/nha-cung-cap")
@Tag(name = "Quản lý Nhà Cung Cấp", description = "API quản lý thông tin các nhà cung cấp nguyên vật liệu")
public class NhaCungCapController {
    private final NhaCungCapService nhaCungCapService;

    public NhaCungCapController(NhaCungCapService nhaCungCapService) {
        this.nhaCungCapService = nhaCungCapService;
    }

    @Operation(summary = "Tạo một nhà cung cấp mới")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tạo nhà cung cấp thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Nhà cung cấp đã tồn tại"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @PostMapping
    @PreAuthorize("hasRole('QUAN_LY')") // Chỉ quản lý mới được tạo nhà cung cấp
    public ResponseEntity<NhaCungCapResponse> createNhaCungCap(@Valid @RequestBody NhaCungCapRequest request) {
        NhaCungCapResponse response = nhaCungCapService.createNhaCungCap(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(summary = "Lấy danh sách tất cả các nhà cung cấp")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách nhà cung cấp thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE')") // Quản lý và nhân viên pha chế có thể xem
    public ResponseEntity<List<NhaCungCapResponse>> getAllNhaCungCap() {
        List<NhaCungCapResponse> responses = nhaCungCapService.getAllNhaCungCap();
        return ResponseEntity.ok(responses);
    }

    @Operation(summary = "Lấy thông tin nhà cung cấp theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tìm thấy nhà cung cấp"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy nhà cung cấp"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE')")
    public ResponseEntity<NhaCungCapResponse> getNhaCungCapById(@PathVariable Long id) {
        NhaCungCapResponse response = nhaCungCapService.getNhaCungCapById(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Cập nhật thông tin nhà cung cấp theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật nhà cung cấp thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Nhà cung cấp đã tồn tại"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy nhà cung cấp"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('QUAN_LY')") // Chỉ quản lý mới được cập nhật nhà cung cấp
    public ResponseEntity<NhaCungCapResponse> updateNhaCungCap(@PathVariable Long id, @Valid @RequestBody NhaCungCapRequest request) {
        NhaCungCapResponse response = nhaCungCapService.updateNhaCungCap(id, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Xóa nhà cung cấp theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa nhà cung cấp thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy nhà cung cấp"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('QUAN_LY')") // Chỉ quản lý mới được xóa nhà cung cấp
    public ResponseEntity<Void> deleteNhaCungCap(@PathVariable Long id) {
        nhaCungCapService.deleteNhaCungCap(id);
        return ResponseEntity.noContent().build();
    }
}