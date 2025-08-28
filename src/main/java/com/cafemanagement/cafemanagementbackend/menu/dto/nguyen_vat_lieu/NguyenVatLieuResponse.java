package com.cafemanagement.cafemanagementbackend.menu.dto.nguyen_vat_lieu;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class NguyenVatLieuResponse {
    private Long id;
    private String tenNguyenLieu;
    private String donViTinh;
    private BigDecimal soLuongTonHienTai;
    private BigDecimal mucCanhBaoTonKho;
}
