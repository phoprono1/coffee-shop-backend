package com.cafemanagement.cafemanagementbackend.inventory.controller;

import com.cafemanagement.cafemanagementbackend.inventory.dto.phieu_nhap_kho.PhieuNhapKhoRequest;
import com.cafemanagement.cafemanagementbackend.inventory.dto.phieu_nhap_kho.PhieuNhapKhoResponse;
import com.cafemanagement.cafemanagementbackend.inventory.service.PhieuNhapKhoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import com.cafemanagement.cafemanagementbackend.employee.repository.NhanVienRepository; // Import để lấy ID
import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien; // Import để lấy ID
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/phieu-nhap-kho")
@Tag(name = "Quản lý Phiếu Nhập Kho", description = "API quản lý các phiếu nhập nguyên vật liệu vào kho")
public class PhieuNhapKhoController {
    private final PhieuNhapKhoService phieuNhapKhoService;
    private final NhanVienRepository nhanVienRepository; // Cần để lấy ID nhân viên từ UserDetails

    public PhieuNhapKhoController(PhieuNhapKhoService phieuNhapKhoService, NhanVienRepository nhanVienRepository) {
        this.phieuNhapKhoService = phieuNhapKhoService;
        this.nhanVienRepository = nhanVienRepository;
    }

    @Operation(summary = "Tạo một phiếu nhập kho mới")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tạo phiếu nhập kho thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Lỗi nghiệp vụ (ví dụ: nguyên vật liệu không tồn tại)"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy nhà cung cấp / nhân viên / nguyên vật liệu")
    })
    @PostMapping
    @PreAuthorize("hasRole('QUAN_LY')") // Chỉ quản lý mới được tạo phiếu nhập kho
    public ResponseEntity<PhieuNhapKhoResponse> createPhieuNhapKho(@Valid @RequestBody PhieuNhapKhoRequest request,
                                                                   @AuthenticationPrincipal UserDetails userDetails) {
        // Lấy ID nhân viên từ UserDetails của người dùng đang đăng nhập
        NhanVien nhanVienNhap = nhanVienRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy thông tin nhân viên đăng nhập."));
        request.setNhanVienId(nhanVienNhap.getId()); // Set ID nhân viên vào request

        PhieuNhapKhoResponse response = phieuNhapKhoService.createPhieuNhapKho(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(summary = "Lấy danh sách tất cả các phiếu nhập kho")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách phiếu nhập kho thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @GetMapping
    @PreAuthorize("hasRole('QUAN_LY')") // Chỉ quản lý mới được xem tất cả phiếu nhập
    public ResponseEntity<List<PhieuNhapKhoResponse>> getAllPhieuNhapKho() {
        List<PhieuNhapKhoResponse> responses = phieuNhapKhoService.getAllPhieuNhapKho();
        return ResponseEntity.ok(responses);
    }

    @Operation(summary = "Lấy thông tin phiếu nhập kho theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tìm thấy phiếu nhập kho"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy phiếu nhập kho"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<PhieuNhapKhoResponse> getPhieuNhapKhoById(@PathVariable Long id) {
        PhieuNhapKhoResponse response = phieuNhapKhoService.getPhieuNhapKhoById(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Cập nhật thông tin phiếu nhập kho theo ID (chỉ thông tin chung)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật phiếu nhập kho thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy phiếu nhập kho"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<PhieuNhapKhoResponse> updatePhieuNhapKho(@PathVariable Long id, @Valid @RequestBody PhieuNhapKhoRequest request) {
        // Lưu ý: Phương thức này trong service hiện tại không cho phép cập nhật chi tiết nhập kho
        // chỉ thông tin chung như nhà cung cấp, ngày nhập, ghi chú.
        PhieuNhapKhoResponse response = phieuNhapKhoService.updatePhieuNhapKho(id, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Xóa phiếu nhập kho theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa phiếu nhập kho thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy phiếu nhập kho"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<Void> deletePhieuNhapKho(@PathVariable Long id) {
        phieuNhapKhoService.deletePhieuNhapKho(id);
        return ResponseEntity.noContent().build();
    }
}