package com.cafemanagement.cafemanagementbackend.employee.dto.lich_lam_viec;

import com.cafemanagement.cafemanagementbackend.employee.dto.ca_lam_viec.CaLamViecResponse;
import com.cafemanagement.cafemanagementbackend.employee.dto.nhan_vien.NhanVienResponse;
import lombok.Data;

import java.time.LocalDate;

@Data
public class LichLamViecResponse {
    private Long id;
    private NhanVienResponse nhanVien;
    private CaLamViecResponse caLamViec;
    private LocalDate ngay;
    private String trangThai;
    private String ghiChu;
}
