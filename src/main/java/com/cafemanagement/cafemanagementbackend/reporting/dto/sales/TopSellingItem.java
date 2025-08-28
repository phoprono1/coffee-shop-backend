// reporting/dto/sales/TopSellingItem.java
package com.cafemanagement.cafemanagementbackend.reporting.dto.sales;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TopSellingItem {
    private Long thucDonId;
    private String tenMon;
    private Long tongSoLuongBan; // Tổng số lượng món bán ra
    private BigDecimal tongDoanhThuTuMon; // Tổng doanh thu từ món đó
}