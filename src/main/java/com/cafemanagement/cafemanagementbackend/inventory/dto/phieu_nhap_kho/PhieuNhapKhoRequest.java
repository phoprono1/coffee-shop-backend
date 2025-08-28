package com.cafemanagement.cafemanagementbackend.inventory.dto.phieu_nhap_kho;

import com.cafemanagement.cafemanagementbackend.inventory.dto.chi_tiet_phieu_nhap_kho.ChiTietPhieuNhapKhoRequest; // Sẽ tạo sau
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class PhieuNhapKhoRequest {
    @NotNull(message = "ID nhà cung cấp không được để trống")
    private Long nhaCungCapId;

    // ID nhân viên nhập kho. Sẽ lấy từ JWT của người đang đăng nhập.
    private Long nhanVienId;

    @NotNull(message = "Ngày nhập không được để trống")
    private LocalDate ngayNhap;

    // tongTienNhap sẽ được tính toán trong service, không cần từ request

    private String ghiChu;

    @Valid // Quan trọng: Áp dụng validation cho các đối tượng lồng nhau
    @NotEmpty(message = "Phiếu nhập kho phải có ít nhất một chi tiết")
    private List<ChiTietPhieuNhapKhoRequest> chiTietPhieuNhapKhos; // Tên list là số nhiều và camelCase
}