package com.cafemanagement.cafemanagementbackend.inventory.dto.chi_tiet_phieu_nhap_kho;

import com.cafemanagement.cafemanagementbackend.menu.dto.nguyen_vat_lieu.NguyenVatLieuResponse; // Sử dụng DTO của NguyenVatLieu
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChiTietPhieuNhapKhoResponse {
    private Long id;
    // Không cần PhieuNhapKhoResponse ở đây để tránh vòng lặp vô hạn và dữ liệu lặp
    private NguyenVatLieuResponse nguyenVatLieu;
    private BigDecimal soLuongNhap;
    private BigDecimal donGiaNhap;
}