// reporting/dto/sales/DailySalesReport.java
package com.cafemanagement.cafemanagementbackend.reporting.dto.sales;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailySalesReport {
    private LocalDate ngay;
    private BigDecimal tongDoanhThu;
    private Long soLuongDonHang;
    private BigDecimal tongGiamGia;
}