package com.cafemanagement.cafemanagementbackend.employee.dto.cham_cong;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckInRequest { // Đổi tên thành CheckInRequest để rõ ràng hơn
    @NotNull(message = "ID nhân viên không được để trống")
    private Long nhanVienId;

    // Không cần gửi thoiGianVao và trangThaiChamCong từ client
    // Server sẽ tự động lấy LocalDateTime.now() và tính toán trạng thái
}