package com.cafemanagement.cafemanagementbackend.menu.dto.nguyen_vat_lieu;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class NguyenVatLieuRequest {
    @NotNull(message = "Tên nguyên liệu không được để trống")
    private String tenNguyenLieu;

    @NotNull(message = "Đơn vị tính không đươợc để trống")
    private String donViTinh;

    @NotNull(message = "Số lượng tồn hiện tại không được để trống")
    private BigDecimal soLuongTonHienTai;

    @NotNull(message = "Mức cảnh báo tồn kho không được để trống")
    private BigDecimal mucCanhBaoTonKho;
}
