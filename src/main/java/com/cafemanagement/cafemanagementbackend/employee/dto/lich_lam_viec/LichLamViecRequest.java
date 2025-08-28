package com.cafemanagement.cafemanagementbackend.employee.dto.lich_lam_viec;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class LichLamViecRequest {
    @NotNull(message = "ID nhân viên không được để trống")
    private Long nhanVienId;

    @NotNull(message = "ID ca làm việc không được để trống")
    private Integer caLamViecId;

    @NotNull(message = "Ngày làm việc không được để trống")
    private LocalDate ngay;

    @NotNull(message = "Trạng thái không được để trống")
    private String trangThai;

    private String ghiChu;
}
