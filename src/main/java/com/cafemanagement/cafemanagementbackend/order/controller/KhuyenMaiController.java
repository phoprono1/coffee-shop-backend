package com.cafemanagement.cafemanagementbackend.order.controller; // Hoặc promotion/controller

import com.cafemanagement.cafemanagementbackend.order.dto.khuyen_mai.KhuyenMaiRequest;
import com.cafemanagement.cafemanagementbackend.order.dto.khuyen_mai.KhuyenMaiResponse;
import com.cafemanagement.cafemanagementbackend.order.service.KhuyenMaiService;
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
@RequestMapping("/api/v1/khuyen-mai")
@Tag(name = "Quản lý Khuyến mãi", description = "API quản lý các chương trình khuyến mãi")
public class KhuyenMaiController {
    private final KhuyenMaiService khuyenMaiService;

    public KhuyenMaiController(KhuyenMaiService khuyenMaiService) {
        this.khuyenMaiService = khuyenMaiService;
    }

    @Operation(summary = "Tạo một chương trình khuyến mãi mới")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tạo khuyến mãi thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Tên khuyến mãi đã tồn tại / Logic ngày tháng sai"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @PostMapping
    @PreAuthorize("hasRole('QUAN_LY')") // Chỉ quản lý mới được tạo khuyến mãi
    public ResponseEntity<KhuyenMaiResponse> createKhuyenMai(@Valid @RequestBody KhuyenMaiRequest request) {
        KhuyenMaiResponse response = khuyenMaiService.createKhuyenMai(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(summary = "Lấy danh sách tất cả các chương trình khuyến mãi")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách khuyến mãi thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('QUAN_LY', 'THU_NGAN')") // Quản lý và Thu ngân có thể xem khuyến mãi
    public ResponseEntity<List<KhuyenMaiResponse>> getAllKhuyenMai() {
        List<KhuyenMaiResponse> responses = khuyenMaiService.getAllKhuyenMai();
        return ResponseEntity.ok(responses);
    }

    @Operation(summary = "Lấy thông tin chương trình khuyến mãi theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tìm thấy khuyến mãi"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy khuyến mãi"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('QUAN_LY', 'THU_NGAN')") // Quản lý và Thu ngân có thể xem chi tiết
    public ResponseEntity<KhuyenMaiResponse> getKhuyenMaiById(@PathVariable Long id) {
        KhuyenMaiResponse response = khuyenMaiService.getKhuyenMaiById(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Cập nhật thông tin chương trình khuyến mãi theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật khuyến mãi thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Tên khuyến mãi đã tồn tại / Logic ngày tháng sai"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy khuyến mãi"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('QUAN_LY')") // Chỉ quản lý mới được cập nhật khuyến mãi
    public ResponseEntity<KhuyenMaiResponse> updateKhuyenMai(@PathVariable Long id, @Valid @RequestBody KhuyenMaiRequest request) {
        KhuyenMaiResponse response = khuyenMaiService.updateKhuyenMai(id, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Xóa chương trình khuyến mãi theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa khuyến mãi thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy khuyến mãi"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('QUAN_LY')") // Chỉ quản lý mới được xóa khuyến mãi
    public ResponseEntity<Void> deleteKhuyenMai(@PathVariable Long id) {
        khuyenMaiService.deleteKhuyenMai(id);
        return ResponseEntity.noContent().build();
    }
}