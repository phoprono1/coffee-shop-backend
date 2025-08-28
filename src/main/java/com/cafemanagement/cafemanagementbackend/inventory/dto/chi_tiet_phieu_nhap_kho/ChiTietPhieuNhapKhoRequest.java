package com.cafemanagement.cafemanagementbackend.inventory.dto.chi_tiet_phieu_nhap_kho;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChiTietPhieuNhapKhoRequest {
    // Không cần phieuNhapKhoId, nó sẽ được gán tự động khi tạo PhieuNhapKho

    @NotNull(message = "ID nguyên vật liệu không được để trống")
    private Long nguyenVatLieuId;

    @NotNull(message = "Số lượng nhập không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Số lượng nhập phải lớn hơn 0")
    private BigDecimal soLuongNhap;

    @NotNull(message = "Đơn giá nhập không được để trống")
    @DecimalMin(value = "0.0", inclusive = true, message = "Đơn giá nhập phải lớn hơn hoặc bằng 0")
    private BigDecimal donGiaNhap;
}