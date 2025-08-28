package com.cafemanagement.cafemanagementbackend.employee.dto.cham_cong;

import com.cafemanagement.cafemanagementbackend.employee.dto.lich_lam_viec.LichLamViecResponse;
import com.cafemanagement.cafemanagementbackend.employee.dto.nhan_vien.NhanVienResponse;
import lombok.Data;

import java.time.LocalDateTime; // Đổi từ LocalTime sang LocalDateTime

@Data
public class ChamCongResponse {
    private Long id;
    private NhanVienResponse nhanVien;
    private LichLamViecResponse lichLamViec;
    private LocalDateTime thoiGianVao; // Đổi sang LocalDateTime
    private LocalDateTime thoiGianRa; // Đổi sang LocalDateTime
    private String trangThaiChamCong; // Đảm bảo đúng tên trường trong DTO
}