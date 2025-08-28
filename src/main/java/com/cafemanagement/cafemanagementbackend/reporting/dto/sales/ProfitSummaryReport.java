// reporting/dto/ProfitSummaryReport.java
package com.cafemanagement.cafemanagementbackend.reporting.dto.sales;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfitSummaryReport {
    private LocalDate ngay; // Hoặc khoảng thời gian (startDate, endDate)
    private BigDecimal tongDoanhThu;
    private BigDecimal tongChiPhiNguyenVatLieu; // Chi phí của NVL đã sử dụng cho các đơn hàng
    private BigDecimal tongLoiNhuanGop; // TongDoanhThu - TongChiPhiNguyenVatLieu
}