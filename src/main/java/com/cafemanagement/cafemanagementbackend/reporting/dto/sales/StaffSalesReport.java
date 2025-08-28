// reporting/dto/sales/StaffSalesReport.java
package com.cafemanagement.cafemanagementbackend.reporting.dto.sales;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StaffSalesReport {
    private Long nhanVienId;
    private String tenNhanVien;
    private String chucVu;
    private BigDecimal tongDoanhThuTaoDon;
    private Long soLuongDonHangTao;
}