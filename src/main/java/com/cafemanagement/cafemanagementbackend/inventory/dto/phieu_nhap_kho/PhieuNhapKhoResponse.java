package com.cafemanagement.cafemanagementbackend.inventory.dto.phieu_nhap_kho;

import com.cafemanagement.cafemanagementbackend.employee.dto.nhan_vien.NhanVienResponse;
import com.cafemanagement.cafemanagementbackend.inventory.dto.nha_cung_cap.NhaCungCapResponse;
import com.cafemanagement.cafemanagementbackend.inventory.dto.chi_tiet_phieu_nhap_kho.ChiTietPhieuNhapKhoResponse; // Sẽ tạo sau
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class PhieuNhapKhoResponse {
    private Long id;
    private NhaCungCapResponse nhaCungCap;
    private NhanVienResponse nhanVienNhap;
    private LocalDate ngayNhap;
    private BigDecimal tongTienNhap;
    private String ghiChu;
    private List<ChiTietPhieuNhapKhoResponse> chiTietPhieuNhapKhos;
}