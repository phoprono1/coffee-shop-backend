// reporting/dto/inventory/LowStockWarning.java
package com.cafemanagement.cafemanagementbackend.reporting.dto.inventory;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LowStockWarning {
    private Long nguyenVatLieuId;
    private String tenNguyenVatLieu;
    private String donViTinh;
    private BigDecimal soLuongTonHienTai;
    private BigDecimal mucCanhBaoTonKho;
}