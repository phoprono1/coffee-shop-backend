package com.cafemanagement.cafemanagementbackend.menu.controller;

import com.cafemanagement.cafemanagementbackend.menu.dto.thuc_don.ThucDonRequest;
import com.cafemanagement.cafemanagementbackend.menu.dto.thuc_don.ThucDonResponse;
import com.cafemanagement.cafemanagementbackend.menu.service.ThucDonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // Thêm import này
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/thuc-don")
@Tag(name = "Quản lý thực đơn", description = "API quản lý thông tin thực đơn")
public class ThucDonController {
    private final ThucDonService thucDonService;

    public ThucDonController(ThucDonService thucDonService) {
        this.thucDonService = thucDonService;
    }

    @Operation(summary = "Tạo món mới cho thực đơn")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tạo món mới thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Tên món đã tồn tại / Danh mục không hợp lệ"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy danh mục")
    })
    @PostMapping
    @PreAuthorize("hasRole('QUAN_LY')") // Chỉ quản lý mới được tạo món
    public ResponseEntity<ThucDonResponse> createThucDon(@Valid @RequestBody ThucDonRequest thucDonRequest) {
        ThucDonResponse thucDonResponse = thucDonService.createThucDon(thucDonRequest);
        return new ResponseEntity<>(thucDonResponse,HttpStatus.CREATED);
    }

    @Operation(summary = "Lấy danh sách tất cả các món trong thực đơn")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách món thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE', 'THU_NGAN', 'PHUC_VU')") // Tất cả nhân viên có thể xem
    public ResponseEntity<List<ThucDonResponse>> getAllThucDon() {
        List<ThucDonResponse> thucDonResponses = thucDonService.getAllThucDon();
        return ResponseEntity.ok(thucDonResponses);
    }

    @Operation(summary = "Lấy thông tin món trong thực đơn theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tìm thấy món trong thực đơn"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy món trong thực đơn"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE', 'THU_NGAN', 'PHUC_VU')")
    public ResponseEntity<ThucDonResponse> getThucDonById(@PathVariable Long id) {
        ThucDonResponse thucDonResponse = thucDonService.getThucDonById(id);
        return ResponseEntity.ok(thucDonResponse);
    }

    @Operation(summary = "Cập nhật thông tin món trong thực đơn theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật món thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Tên món đã tồn tại / Danh mục không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy món trong thực đơn"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('QUAN_LY')") // Chỉ quản lý mới được cập nhật món
    public ResponseEntity<ThucDonResponse> updateThucDon(@PathVariable Long id, @Valid @RequestBody ThucDonRequest thucDonRequest) {
        ThucDonResponse thucDonResponse = thucDonService.updateThucDon(id, thucDonRequest);
        return ResponseEntity.ok(thucDonResponse);
    }

    @Operation(summary = "Xóa món trong thực đơn theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa món trong thực đơn thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy món trong thực đơn"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
            @ApiResponse(responseCode = "409", description = "Không thể xóa món đang có trong đơn hàng hoặc công thức")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('QUAN_LY')") // Chỉ quản lý mới được xóa món
    public ResponseEntity<Void> deleteThucDon(@PathVariable Long id) { // Thay đổi về ResponseEntity<Void> cho 204 No Content
        thucDonService.deleteThucDon(id);
        return ResponseEntity.noContent().build();
    }
}