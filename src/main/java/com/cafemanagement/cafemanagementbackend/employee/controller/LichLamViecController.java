package com.cafemanagement.cafemanagementbackend.employee.controller;

import com.cafemanagement.cafemanagementbackend.employee.dto.lich_lam_viec.LichLamViecRequest;
import com.cafemanagement.cafemanagementbackend.employee.dto.lich_lam_viec.LichLamViecResponse;
import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import com.cafemanagement.cafemanagementbackend.employee.repository.NhanVienRepository;
import com.cafemanagement.cafemanagementbackend.employee.service.LichLamViecService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // Thêm import này
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/lich-lam-viec")
@Tag(name = "Quản lý lịch làm việc", description = "API quản lý thông tin lịch làm việc")
public class LichLamViecController {
    private final LichLamViecService lichLamViecService;
    private final NhanVienRepository nhanVienRepository;

    public LichLamViecController(LichLamViecService lichLamViecService, NhanVienRepository nhanVienRepository) {
        this.lichLamViecService = lichLamViecService;
        this.nhanVienRepository = nhanVienRepository;
    }

    @Operation(summary = "Nhân viên gửi yêu cầu đăng ký lịch làm việc mới")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Yêu cầu đăng ký lịch làm việc thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Nhân viên đã có lịch vào ngày này"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy nhân viên/ca làm việc")
    })
    @PostMapping("/register")
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE', 'THU_NGAN', 'PHUC_VU')")
    public ResponseEntity<LichLamViecResponse> requestShiftRegistration(@Valid @RequestBody LichLamViecRequest lichLamViecRequest,
                                                                        @AuthenticationPrincipal UserDetails userDetails) {

        // KIỂM TRA QUYỀN TRƯỚC
        boolean isManager = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_QUAN_LY"));

        // Nếu không phải quản lý, thì phải tự đăng ký cho chính mình
        if (!isManager) {
            NhanVien nhanVienDangNhap = nhanVienRepository.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy thông tin nhân viên đăng nhập."));
            if (!nhanVienDangNhap.getId().equals(lichLamViecRequest.getNhanVienId())) {
                throw new RuntimeException("Bạn không được phép đăng ký lịch làm việc cho nhân viên khác.");
            }
        }
        // Nếu là quản lý, bỏ qua kiểm tra này và cho phép thực hiện

        LichLamViecResponse lichLamViecResponse = lichLamViecService.requestShiftRegistration(lichLamViecRequest);
        return new ResponseEntity<>(lichLamViecResponse, HttpStatus.CREATED);
    }

    @Operation(summary = "Lấy danh sách tất cả lịch làm việc")
    @GetMapping
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE', 'THU_NGAN', 'PHUC_VU')")
    public ResponseEntity<List<LichLamViecResponse>> getAllLichLamViec(
            @RequestParam(required = false) Long nhanVienId
    ) {
        List<LichLamViecResponse> lichLamViecResponses;
        if (nhanVienId != null) {
            // Nếu có nhanVienId, gọi service để lọc
            lichLamViecResponses = lichLamViecService.getLichLamViecByNhanVienId(nhanVienId);
        } else {
            // Nếu không, lấy tất cả (cho quản lý)
            lichLamViecResponses = lichLamViecService.getAllLichLamViec();
        }
        return ResponseEntity.ok().body(lichLamViecResponses);
    }

    @Operation(summary = "Lấy thông tin lịch làm việc theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tìm thấy lịch làm việc"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy lịch làm việc")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('QUAN_LY', 'NHAN_VIEN_PHA_CHE', 'THU_NGAN', 'PHUC_VU')")
    public ResponseEntity<LichLamViecResponse> getLichLamViecById(@PathVariable Long id) {
        LichLamViecResponse lichLamViecResponse = lichLamViecService.getLichLamViecById(id);
        return ResponseEntity.ok().body(lichLamViecResponse);
    }

    @Operation(summary = "Quản lý cập nhật thông tin chi tiết lịch làm việc (không bao gồm trạng thái)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật lịch làm việc thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy lịch làm việc")
    })
    @PutMapping("/{id}") // Endpoint này dành cho quản lý để chỉnh sửa
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<LichLamViecResponse> updateLichLamViecByManager(@PathVariable Long id, @Valid @RequestBody LichLamViecRequest lichLamViecRequest) {
        LichLamViecResponse lichLamViecResponse = lichLamViecService.updateLichLamViecByManager(id, lichLamViecRequest);
        return ResponseEntity.ok().body(lichLamViecResponse);
    }

    @Operation(summary = "Quản lý duyệt hoặc từ chối lịch làm việc")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Duyệt/từ chối lịch làm việc thành công"),
            @ApiResponse(responseCode = "400", description = "Trạng thái không hợp lệ / Chuyển đổi trạng thái không cho phép"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy lịch làm việc")
    })
    @PatchMapping("/{id}/status") // Dùng PATCH cho cập nhật một phần (chỉ trạng thái)
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<LichLamViecResponse> approveOrRejectShift(@PathVariable Long id, @RequestParam String status) {
        LichLamViecResponse lichLamViecResponse = lichLamViecService.approveOrRejectShift(id, status);
        return ResponseEntity.ok().body(lichLamViecResponse);
    }


    @Operation(summary = "Xóa lịch làm việc theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa lịch làm việc thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy lịch làm việc")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<Void> deleteLichLamViec(@PathVariable Long id) { // Thay đổi về ResponseEntity<Void> cho 204 No Content
        lichLamViecService.deleteLichLamViec(id);
        return ResponseEntity.noContent().build();
    }
}