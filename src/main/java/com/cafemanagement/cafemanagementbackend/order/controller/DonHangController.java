package com.cafemanagement.cafemanagementbackend.order.controller;

import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import com.cafemanagement.cafemanagementbackend.employee.repository.NhanVienRepository;
import com.cafemanagement.cafemanagementbackend.order.dto.don_hang.DonHangRequest;
import com.cafemanagement.cafemanagementbackend.order.dto.don_hang.DonHangResponse;
import com.cafemanagement.cafemanagementbackend.order.service.DonHangService;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/don-hang")
@Tag(name = "Quản lý Đơn hàng", description = "API quản lý thông tin các đơn hàng trong quán cà phê")
public class DonHangController {
    private final DonHangService donHangService;
    private final NhanVienRepository nhanVienRepository; // Cần để lấy ID nhân viên từ UserDetails

    public DonHangController(DonHangService donHangService, NhanVienRepository nhanVienRepository) {
        this.donHangService = donHangService;
        this.nhanVienRepository = nhanVienRepository;
    }

    @Operation(summary = "Tạo một đơn hàng mới")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tạo đơn hàng thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Lỗi nghiệp vụ (ví dụ: bàn không khả dụng)"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy món ăn/đồ uống/bàn")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE', 'THU_NGAN', 'PHUC_VU')") // Nhân viên tại kiosk tạo đơn hàng
    public ResponseEntity<DonHangResponse> createDonHang(@Valid @RequestBody DonHangRequest donHangRequest,
                                                         @AuthenticationPrincipal UserDetails userDetails) {
        // Lấy ID nhân viên từ UserDetails của người dùng đang đăng nhập
        NhanVien nhanVienTao = nhanVienRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy thông tin nhân viên đăng nhập."));
        donHangRequest.setNhanVienId(nhanVienTao.getId()); // Set ID nhân viên vào request

        DonHangResponse donHangResponse = donHangService.createDonHang(donHangRequest);
        return new ResponseEntity<>(donHangResponse, HttpStatus.CREATED);
    }

    @Operation(summary = "Lấy danh sách tất cả các đơn hàng")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách đơn hàng thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE', 'THU_NGAN', 'PHUC_VU')") // Tất cả nhân viên có thể xem đơn hàng
    public ResponseEntity<List<DonHangResponse>> getAllDonHang() {
        List<DonHangResponse> donHangResponses = donHangService.getAllDonHang();
        return ResponseEntity.ok(donHangResponses);
    }

    @Operation(summary = "Lấy thông tin đơn hàng theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE', 'THU_NGAN', 'PHUC_VU')")
    public ResponseEntity<DonHangResponse> getDonHangById(@PathVariable Long id) {
        DonHangResponse donHangResponse = donHangService.getDonHangById(id);
        return ResponseEntity.ok(donHangResponse);
    }

    @Operation(summary = "Cập nhật trạng thái của đơn hàng")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật trạng thái đơn hàng thành công"),
            @ApiResponse(responseCode = "400", description = "Trạng thái không hợp lệ / Chuyển đổi trạng thái không cho phép"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @PatchMapping("/{id}/trang-thai") // Sử dụng PATCH cho cập nhật một phần (chỉ trạng thái)
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE')") // Quản lý hoặc nhân viên pha chế có thể cập nhật trạng thái
    public ResponseEntity<DonHangResponse> updateTrangThaiDonHang(@PathVariable Long id, @RequestParam String status) {
        DonHangResponse donHangResponse = donHangService.updateTrangThaiDonHang(id, status);
        return ResponseEntity.ok(donHangResponse);
    }

    @Operation(summary = "Gán bàn cho một đơn hàng")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Gán bàn thành công"),
            @ApiResponse(responseCode = "400", description = "Đơn hàng đã có bàn / Bàn không khả dụng"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng hoặc bàn"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @PatchMapping("/{orderId}/assign-table/{banId}")
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE', 'THU_NGAN', 'PHUC_VU')") // Nhân viên cũng có thể gán bàn sau
    public ResponseEntity<DonHangResponse> assignTableToOrder(@PathVariable Long orderId, @PathVariable Long banId) {
        DonHangResponse donHangResponse = donHangService.assignTableToOrder(orderId, banId);
        return ResponseEntity.ok(donHangResponse);
    }

    @Operation(summary = "Xóa đơn hàng theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa đơn hàng thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('QUAN_LY')") // Chỉ quản lý mới có quyền xóa đơn hàng
    public ResponseEntity<Void> deleteDonHang(@PathVariable Long id) {
        donHangService.deleteDonHang(id);
        return ResponseEntity.noContent().build();
    }
}